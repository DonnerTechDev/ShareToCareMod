package sharetocare.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import sharetocare.ShareToCare;
import sharetocare.SharingState;
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RenderHudLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
*///?} else if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
*///?} else if >=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
*///?} else {
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
//?}

/**
 * While offering, the crosshair becomes a small gift box.
 *
 * <p>Uses NeoForge's crosshair layer event instead of patching the HUD. On 1.21.1 the icon is drawn
 * with the same inverting blend as the vanilla crosshair (and the F3 axis crosshair is left alone).
 * On later versions, the vanilla crosshair pipeline provides the same inversion.
 */
final class GiftCrosshair {
    /** Sprite in the GUI atlas: assets/share_to_care/textures/gui/sprites/hud/gift.png */
    //? if >=1.21.11 {
    /*private static final Identifier GIFT_SPRITE = ShareToCare.id("hud/gift");
    *///?} else {
    private static final ResourceLocation GIFT_SPRITE = ShareToCare.id("hud/gift");
    //?}
    private static final int SIZE = 15; // same footprint as the vanilla crosshair

    private GiftCrosshair() {}

    /** Whether the gift replaces the crosshair this frame. */
    private static boolean shouldReplace(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || !SharingState.isOffering(player)) {
            return false;
        }
        // Vanilla draws no crosshair in third person either.
        return minecraft.options.getCameraType().isFirstPerson();
    }

    //? if >=26.4 {
    /*static void onRenderLayer(RenderHudLayerEvent.Pre event) {
        if (!VanillaHudLayers.CROSSHAIR.equals(event.getName()) || !shouldReplace(Minecraft.getInstance())) {
            return;
        }
        event.setCanceled(true);
        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        graphics.blitSprite(GuiPipeline.CROSSHAIR, GIFT_SPRITE,
                (graphics.guiWidth() - SIZE) / 2, (graphics.guiHeight() - SIZE) / 2, SIZE, SIZE);
    }
    *///?} else if >=26.1 {
    /*static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        if (!VanillaGuiLayers.CROSSHAIR.equals(event.getName()) || !shouldReplace(Minecraft.getInstance())) {
            return;
        }
        event.setCanceled(true);
        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        graphics.blitSprite(RenderPipelines.CROSSHAIR, GIFT_SPRITE,
                (graphics.guiWidth() - SIZE) / 2, (graphics.guiHeight() - SIZE) / 2, SIZE, SIZE);
    }
    *///?} else if >=1.21.11 {
    /*static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        if (!VanillaGuiLayers.CROSSHAIR.equals(event.getName()) || !shouldReplace(Minecraft.getInstance())) {
            return;
        }
        event.setCanceled(true);
        GuiGraphics graphics = event.getGuiGraphics();
        graphics.blitSprite(RenderPipelines.CROSSHAIR, GIFT_SPRITE,
                (graphics.guiWidth() - SIZE) / 2, (graphics.guiHeight() - SIZE) / 2, SIZE, SIZE);
    }
    *///?} else {
    static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        if (!VanillaGuiLayers.CROSSHAIR.equals(event.getName())) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (!shouldReplace(minecraft)) {
            return;
        }
        LocalPlayer player = minecraft.player;
        if (minecraft.gui.getDebugOverlay().showDebugScreen()
                && !player.isReducedDebugInfo()
                && !minecraft.options.reducedDebugInfo().get()) {
            return; // keep the F3 axis crosshair
        }

        event.setCanceled(true);
        GuiGraphics graphics = event.getGuiGraphics();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
                GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        graphics.blitSprite(GIFT_SPRITE, (graphics.guiWidth() - SIZE) / 2, (graphics.guiHeight() - SIZE) / 2, SIZE, SIZE);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }
    //?}
}
