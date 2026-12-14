package sharetocare.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import sharetocare.SharingState;
//? if >=1.21.11 {
/*import java.util.function.BiConsumer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
*///?} else {
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
//?}

/**
 * Third person: the main arm is stretched forward, following where the head looks.
 *
 * <p>Implemented as a custom {@link HumanoidModel.ArmPose} (NeoForge enum extension, see
 * {@code META-INF/enumextensions.json}). HumanoidModel applies it through NeoForge's own hook,
 * the same way vanilla applies the bow or spyglass poses, so no model code is replaced and other
 * animation mods keep working. On 1.21.1 the pose is set on the model right before a player is
 * rendered; from 1.21.2 on, models read render states, so it is set while the state is extracted.
 */
public final class OfferingArmPose {
    private static final float ARM_FORWARD = 1.35F; // slightly below straight ahead (PI/2)
    private static final float ARM_INWARD = 0.2F;
    private static final float MIN_HEAD_PITCH = -0.7F;
    private static final float MAX_HEAD_PITCH = 0.9F;

    private OfferingArmPose() {}

    /** Kept in its own class so that resolving the enum entry loads as little as possible. */
    @SuppressWarnings("unused") // referenced from META-INF/enumextensions.json
    public static final class EnumParams {
        //? if >=1.21.11 {
        /*public static final EnumProxy<HumanoidModel.ArmPose> ENUM_PARAMS = new EnumProxy<>(
                HumanoidModel.ArmPose.class, false, false, (IArmPoseTransformer) OfferingArmPose::applyPose);
        *///?} else {
        public static final EnumProxy<HumanoidModel.ArmPose> ENUM_PARAMS = new EnumProxy<>(
                HumanoidModel.ArmPose.class, false, (IArmPoseTransformer) OfferingArmPose::applyPose);
        //?}

        private EnumParams() {}
    }

    //? if >=1.21.11 {
    /*static void applyPose(HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm) {
    *///?} else {
    static void applyPose(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
    //?}
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        float headPitch = Math.clamp(model.head.xRot, MIN_HEAD_PITCH, MAX_HEAD_PITCH);
        part.xRot = headPitch - ARM_FORWARD;
        part.yRot = model.head.yRot + (right ? -ARM_INWARD : ARM_INWARD);
    }

    //? if >=1.21.11 {
    /*// Runs for every player and mannequin render state, after vanilla has filled it in. The raw
    // renderer class is used on purpose: a parameterised type token for AvatarRenderer cannot
    // satisfy the event's bound check, and the entity type is tested below anyway.
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void registerStateModifier(RegisterRenderStateModifiersEvent event) {
        BiConsumer<Entity, AvatarRenderState> modifier = OfferingArmPose::extractPose;
        event.registerEntityModifier((Class) AvatarRenderer.class, (BiConsumer) modifier);
    }

    private static void extractPose(Entity entity, AvatarRenderState state) {
        if (!(entity instanceof Player player) || !SharingState.isOffering(player)) {
            return;
        }
        HumanoidModel.ArmPose pose = EnumParams.ENUM_PARAMS.getValue();
        if (player.getMainArm() == HumanoidArm.RIGHT) {
            state.rightArmPose = pose;
        } else {
            state.leftArmPose = pose;
        }
    }
    *///?} else {
    static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (!SharingState.isOffering(player)) {
            return;
        }
        // The renderer has already chosen the arm poses for this frame; replace the main arm's.
        HumanoidModel<?> model = event.getRenderer().getModel();
        HumanoidModel.ArmPose pose = EnumParams.ENUM_PARAMS.getValue();
        if (player.getMainArm() == HumanoidArm.RIGHT) {
            model.rightArmPose = pose;
        } else {
            model.leftArmPose = pose;
        }
    }
    //?}
}
