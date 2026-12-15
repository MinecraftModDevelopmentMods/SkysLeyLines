import java.nio.file.Path;
import net.minecraft.nbt.*;

/** Edits disposable validation fixtures only. Compile against this target's mapped Minecraft jar. */
public final class NbtFixtureTool {
    public static void main(String[] args) throws Exception {
        Path file=Path.of(args[1]).toAbsolutePath().normalize();
        Path allowed=Path.of(args[2]).toAbsolutePath().normalize();
        if(!file.startsWith(allowed)) throw new IllegalArgumentException("Fixture escaped validation root");
        CompoundTag root=NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
        if(args[0].equals("inspect-ley")) {
            System.out.println(root.getCompound("data"));
            return;
        } else if(args[0].equals("visual")) {
            CompoundTag data=root.getCompound("Data");
            data.putBoolean("allowCommands",true);
            data.putInt("GameType",1);
            data.putInt("SpawnX",Integer.parseInt(args[3]));
            data.putInt("SpawnY",Integer.parseInt(args[4]));
            data.putInt("SpawnZ",Integer.parseInt(args[5]));
            CompoundTag rules=data.getCompound("GameRules"); rules.putString("spawnRadius","0"); data.put("GameRules",rules);
        } else if(args[0].equals("visual-player")) {
            CompoundTag data=root.getCompound("Data");
            data.putBoolean("allowCommands",true);
            data.putLong("DayTime",6000);
            data.putBoolean("raining",false); data.putBoolean("thundering",false);
            data.getCompound("GameRules").putString("doDaylightCycle","false");
            CompoundTag player=data.getCompound("Player");
            data.put("Player", player);
            player.putString("Dimension", "minecraft:overworld");
            player.putInt("playerGameType", 1);
            player.putFloat("Health", 20);
            player.putInt("foodLevel", 20);
            ListTag pos=new ListTag();
            pos.add(DoubleTag.valueOf(Double.parseDouble(args[3])));
            pos.add(DoubleTag.valueOf(Double.parseDouble(args[4])));
            pos.add(DoubleTag.valueOf(Double.parseDouble(args[5])));
            player.put("Pos",pos);
            ListTag rotation=new ListTag(); rotation.add(FloatTag.valueOf(180)); rotation.add(FloatTag.valueOf(15));
            player.put("Rotation",rotation);
            CompoundTag abilities=player.getCompound("abilities");
            abilities.putBoolean("flying",true); abilities.putBoolean("mayfly",true);
            abilities.putBoolean("instabuild",true); abilities.putBoolean("invulnerable",true);
            abilities.putFloat("flySpeed", 0.05F); abilities.putFloat("walkSpeed",0.1F);
            player.put("abilities", abilities);
            ListTag inventory=new ListTag();
            for(int slot=0;slot<2;slot++) {
                CompoundTag item=new CompoundTag(); item.putByte("Slot",(byte)slot); item.putInt("count",1);
                item.putString("id",slot==0?"skysleylines:dowsing_rods":"skysleylines:ley_meter"); inventory.add(item);
            }
            player.put("Inventory",inventory); player.putInt("SelectedItemSlot",0);
        } else if(args[0].equals("unsupported")) {
            root.getCompound("data").putInt("schema",99);
        } else throw new IllegalArgumentException("Unknown fixture mode");
        NbtIo.writeCompressed(root,file);
        System.out.println("Prepared disposable "+args[0]+" fixture: "+file);
    }
}
