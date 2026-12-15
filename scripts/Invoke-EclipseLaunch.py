"""Run the generated Eclipse Java launch in an independent validation directory.

This uses Eclipse's explicit runtime entries, not Gradle runClient's classpath.
The legacy project-classpath option is only for reproducing the old failure.
"""
import argparse
import json
import os
from pathlib import Path
import re
import shlex
import shutil
import subprocess
import time
import xml.etree.ElementTree as ET

PROJECT = Path(__file__).resolve().parents[1]


def arguments(text):
    lexer = shlex.shlex(text, posix=True)
    lexer.whitespace_split = True
    lexer.commenters = ''
    lexer.escape = ''  # Backslashes in Eclipse's Windows paths are literal.
    return list(lexer)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('side', choices=['Client', 'Server'])
    parser.add_argument('name')
    parser.add_argument('--java-home', required=True)
    parser.add_argument('--launch-directory', type=Path)
    parser.add_argument('--project-classpath', action='store_true')
    parser.add_argument('--copy-world', type=Path)
    parser.add_argument('--expected-failure', action='store_true')
    options = parser.parse_args()
    if not re.fullmatch('[a-z0-9-]+', options.name):
        raise ValueError('Use a simple validation name')
    run = PROJECT / 'build/validation' / options.name
    run.mkdir()  # Never overwrite an earlier receipt or a user world.
    launch_dir = options.launch_directory or PROJECT / '.eclipse/configurations'
    launch = ET.parse(launch_dir / f'SkysLeyLines - run{options.side}Slim.launch').getroot()
    values = {entry.get('key'): entry.get('value') for entry in launch.findall('stringAttribute')}
    vm = arguments(values['org.eclipse.jdt.launching.VM_ARGUMENTS'])
    game = arguments(values['org.eclipse.jdt.launching.PROGRAM_ARGUMENTS'])
    if options.project_classpath:
        model = ET.parse(PROJECT / '.classpath').getroot()
        classpath = [str(PROJECT / 'bin/main')] + [entry.get('path') for entry in model
                     if entry.get('kind') == 'lib']
    else:
        entries = launch.find("listAttribute[@key='org.eclipse.jdt.launching.CLASSPATH']")
        if entries is None:
            raise ValueError('Regenerate the explicit Eclipse runtime classpath first')
        classpath = [ET.fromstring(entry.get('value')).get('externalArchive') for entry in entries]
        if not all(classpath):
            raise ValueError('Only explicit archive/directory entries are accepted')
    environment = os.environ.copy()
    for entry in launch.findall("mapAttribute[@key='org.eclipse.debug.core.environmentVariables']/mapEntry"):
        environment[entry.get('key')] = entry.get('value')
    if options.side == 'Server':
        (run / 'eula.txt').write_text('eula=true\n')
        (run / 'server.properties').write_text('server-ip=127.0.0.1\nserver-port=0\nlevel-seed=42\n'
                                             'view-distance=2\nsimulation-distance=2\nonline-mode=false\n')
    else:
        (run / 'options.txt').write_text('fullscreen:false\nguiScale:2\nrenderDistance:5\n'
                                        'simulationDistance:5\nmaxFps:60\npauseOnLostFocus:false\n')
        game += ['--width', '960', '--height', '540', '--username', 'LeyLinesEclipseProbe']
        if options.copy_world:
            source = options.copy_world.resolve()
            if not source.is_relative_to(PROJECT / 'build/validation'):
                raise ValueError('Only this project\'s disposable worlds may be copied')
            shutil.copytree(source, run / 'saves/Eclipse Check')
            game += ['--quickPlaySingleplayer', 'Eclipse Check']
    command = [str(Path(options.java_home) / 'bin/java.exe'), '-Xmx2G', '-XX:ActiveProcessorCount=4', *vm,
               '-cp', os.pathsep.join(classpath), values['org.eclipse.jdt.launching.MAIN_TYPE'], *game]
    (run / 'launch-inputs.json').write_text(json.dumps({'command': command, 'classpath': classpath,
        'environment': {key: environment[key] for key in ['MOD_CLASSES', 'MCP_MAPPINGS'] if key in environment}}, indent=2))
    with (run / 'console.log').open('w', encoding='utf-8') as output:
        process = subprocess.Popen(command, cwd=run, env=environment, stdin=subprocess.PIPE,
                                   stdout=output, stderr=subprocess.STDOUT)
        (run / 'owned.pid').write_text(str(process.pid))
        deadline = time.monotonic() + 180
        while process.poll() is None:
            if options.side == 'Server' and not options.expected_failure:
                log = run / 'logs/latest.log'
                if log.exists() and 'Done (' in log.read_text(encoding='utf-8', errors='replace'):
                    process.stdin.write(b'save-all flush\nstop\n')
                    process.stdin.flush()
                    process.wait(timeout=45)
                    break
            if time.monotonic() > deadline and (options.side == 'Server' or options.expected_failure):
                process.terminate()
                raise TimeoutError('Owned validation server did not become ready')
            time.sleep(0.25)
        code = process.wait()
    (run / 'exit-code.txt').write_text(str(code))
    print(f'ECLIPSE_LAUNCH_EXIT {options.name} {code}', flush=True)
    if options.expected_failure:
        text = (run / 'console.log').read_text(encoding='utf-8', errors='replace')
        if code == 0 or not re.search(r'ResolutionException: Module .* reads (?:more than one|another) module named ', text):
            raise AssertionError('The old Eclipse module collision did not reproduce')
        print('EXPECTED_DUPLICATE_MODULE_COLLISION_REPRODUCED', flush=True)
    elif code != 0:
        raise RuntimeError(f'Eclipse launch exited {code}; inspect the complete console/logs')


if __name__ == '__main__':
    main()
