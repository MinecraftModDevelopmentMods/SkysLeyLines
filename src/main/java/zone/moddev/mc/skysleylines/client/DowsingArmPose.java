package zone.moddev.mc.skysleylines.client;

import net.minecraft.client.model.HumanoidModel;

import net.minecraftforge.client.IArmPoseTransformer;

/** Isolated parameter holder: runtime enum extension can initialize before mod construction. */
public final class DowsingArmPose {
    public static final HumanoidModel.ArmPose DOWSING = HumanoidModel.ArmPose.create("SKYSLEYLINES_DOWSING", true,
            (IArmPoseTransformer) (model, entity, arm) -> {
                model.leftArm.xRot = model.rightArm.xRot = -0.95f;
                model.leftArm.yRot = model.rightArm.yRot = 0;
                model.leftArm.zRot = model.rightArm.zRot = 0;
            });
    private DowsingArmPose() {}
}
