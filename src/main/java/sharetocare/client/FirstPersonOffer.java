package sharetocare.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CrossbowItem;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * First person: while offering, the main hand moves toward the middle of the screen and turns
 * slightly inward, as if handing the item over.
 *
 * <p>Nothing is drawn here. Right before vanilla draws the main hand, the top pose of the hand
 * {@link PoseStack} is shifted; right before it draws the off hand, the pose is put back exactly
 * as it was. The hand and the item are therefore rendered by vanilla's own first-person code with
 * every hook other mods put there (Create tools, maps, custom item renderers), and no private
 * vanilla method or access transformer is needed on any Minecraft version.
 */
final class FirstPersonOffer {
    // Where vanilla puts the held item in first person; rotations pivot around this point.
    private static final float ANCHOR_X = 0.56F;
    private static final float ANCHOR_Y = -0.52F;
    private static final float ANCHOR_Z = -0.72F;

    // Full offset at the end of the animation.
    private static final float SHIFT_TO_CENTER = 0.20F;
    private static final float LIFT = 0.10F;
    private static final float PUSH_FORWARD = 0.14F;
    private static final float TURN_INWARD_DEGREES = 20.0F;
    private static final float TILT_AWAY_DEGREES = 8.0F;

    private static final Matrix4f SAVED_POSE = new Matrix4f();
    private static final Matrix3f SAVED_NORMAL = new Matrix3f();
    /** The stack whose top pose was shifted this frame, or null. */
    private static PoseStack shiftedStack;

    private FirstPersonOffer() {}

    static void onRenderMainHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        shiftedStack = null; // a new frame; never restore into a stack from an earlier one
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !offHandIsDrawnToo(player)) {
            return;
        }
        float t = OfferAnimation.progress(event.getPartialTick());
        if (t <= 0.001F) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        PoseStack.Pose top = poseStack.last();
        SAVED_POSE.set(top.pose());
        SAVED_NORMAL.set(top.normal());
        shiftedStack = poseStack;

        float side = player.getMainArm() == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.translate(-side * SHIFT_TO_CENTER * t, LIFT * t, -PUSH_FORWARD * t);
        poseStack.translate(side * ANCHOR_X, ANCHOR_Y, ANCHOR_Z);
        //? if >=26.3 {
        /*poseStack.rotateDegrees(Axis.YP, side * TURN_INWARD_DEGREES * t);
        poseStack.rotateDegrees(Axis.XP, -TILT_AWAY_DEGREES * t);
        *///?} else {
        poseStack.mulPose(Axis.YP.rotationDegrees(side * TURN_INWARD_DEGREES * t));
        poseStack.mulPose(Axis.XP.rotationDegrees(-TILT_AWAY_DEGREES * t));
        //?}
        poseStack.translate(-side * ANCHOR_X, -ANCHOR_Y, -ANCHOR_Z);
    }

    static void onRenderOffHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.OFF_HAND || shiftedStack == null) {
            return;
        }
        if (event.getPoseStack() == shiftedStack) {
            PoseStack.Pose top = shiftedStack.last();
            top.pose().set(SAVED_POSE);
            top.normal().set(SAVED_NORMAL);
        }
        shiftedStack = null;
    }

    /**
     * Vanilla skips the off hand while an item is being used with a bow-like item around, and when
     * a charged crossbow is in the main hand. The pose is only restored when the off hand is drawn,
     * so the effect stays off in exactly those cases (offering is impossible then anyway; this only
     * matters for the last frames of the release animation).
     */
    private static boolean offHandIsDrawnToo(LocalPlayer player) {
        return !player.isUsingItem() && !CrossbowItem.isCharged(player.getMainHandItem());
    }
}
