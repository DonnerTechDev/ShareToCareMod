package sharetocare.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import sharetocare.SharingState;
import sharetocare.network.ShareIntentPayload;
//? if >=1.21.11 {
/*import net.neoforged.neoforge.client.network.ClientPacketDistributor;
*///?} else {
import net.neoforged.neoforge.network.PacketDistributor;
//?}

/** Handles hold-to-offer and the optional toggle mode. */
final class ShareKey {
    //? if >=26.3 {
    /*// 26.3 moved input to SDL: key codes are scancodes and KEYSYM became KEYBOARD.
    static final KeyMapping MAPPING = new KeyMapping(
            "key.share_to_care.share",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_G,
            KeyMapping.Category.INVENTORY);
    *///?} else if >=1.21.11 {
    /*static final KeyMapping MAPPING = new KeyMapping(
            "key.share_to_care.share",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_G,
            KeyMapping.Category.INVENTORY);
    *///?} else {
    static final KeyMapping MAPPING = new KeyMapping(
            "key.share_to_care.share",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_G,
            "key.categories.inventory");
    //?}

    /** Ticks to wait before asking again when the server disagrees with us. */
    private static final int RETRY_TICKS = 10;

    private static LocalPlayer knownPlayer;
    private static boolean lastRequest;
    private static int retryCooldown;
    private static final ShareKeyPress PRESS = new ShareKeyPress();
    private static boolean toggled;
    private static boolean wasToggleMode;
    private static int offeredSlot;
    private static ItemStack offeredItem = ItemStack.EMPTY;

    private ShareKey() {}

    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        boolean hadClick = false;
        while (MAPPING.consumeClick()) {
            hadClick = true;
        }
        boolean active = player != null && minecraft.getConnection() != null
                && minecraft.isWindowActive() && KeyConflictContext.IN_GAME.isActive();
        boolean down = MAPPING.isDown();
        boolean pressed = PRESS.tick(active, down, hadClick, player != knownPlayer);
        if (player == null || minecraft.getConnection() == null) {
            knownPlayer = null;
            toggled = false;
            offeredItem = ItemStack.EMPTY;
            OfferAnimation.reset();
            return;
        }
        if (player != knownPlayer) {
            // New entity after joining, respawning or changing dimension: start from scratch.
            knownPlayer = player;
            lastRequest = false;
            retryCooldown = 0;
            toggled = false;
            offeredItem = ItemStack.EMPTY;
            OfferAnimation.reset();
        }
        if (retryCooldown > 0) {
            retryCooldown--;
        }

        boolean toggleMode = ClientConfig.TOGGLE_SHARING.get();
        boolean canShare = SharingState.canShare(player);

        if (toggleMode != wasToggleMode) {
            toggled = false;
            offeredItem = ItemStack.EMPTY;
            wasToggleMode = toggleMode;
        }
        if (toggleMode) {
            //? if >=1.21.11 {
            /*int slot = player.getInventory().getSelectedSlot();
            *///?} else {
            int slot = player.getInventory().selected;
            //?}
            if (toggled && (!canShare || slot != offeredSlot
                    || !ItemStack.isSameItemSameComponents(offeredItem, player.getMainHandItem())
                    || (lastRequest && !SharingState.isFlagged(player)))) {
                toggled = false;
                offeredItem = ItemStack.EMPTY;
                // A cancellation never starts a new offer on the same press.
                pressed = false;
            }
            if (pressed) {
                toggled = !toggled && canShare;
                if (toggled) {
                    offeredSlot = slot;
                    offeredItem = player.getMainHandItem().copy();
                } else {
                    offeredItem = ItemStack.EMPTY;
                }
            }
        }
        boolean wanted = toggleMode ? toggled : down && canShare;
        boolean current = SharingState.isFlagged(player);
        if (wanted != lastRequest || (wanted != current && retryCooldown == 0)) {
            lastRequest = wanted;
            retryCooldown = RETRY_TICKS;
            // Predict locally so the pose and crosshair react without waiting a round trip.
            SharingState.setLocal(player, wanted);
            //? if >=1.21.11 {
            /*ClientPacketDistributor.sendToServer(new ShareIntentPayload(wanted));
            *///?} else {
            PacketDistributor.sendToServer(new ShareIntentPayload(wanted));
            //?}
        }

        OfferAnimation.tick(SharingState.isOffering(player));
    }
}
