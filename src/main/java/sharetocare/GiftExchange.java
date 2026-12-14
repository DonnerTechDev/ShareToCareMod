package sharetocare;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Right-clicking a player who is offering takes their main-hand item.
 *
 * <ul>
 * <li>Empty main hand: the whole stack goes straight into it.</li>
 * <li>Otherwise it goes into the inventory. Whatever does not fit stays with the giver,
 *     so items are never deleted when the inventory is almost full.</li>
 * </ul>
 */
final class GiftExchange {
    private GiftExchange() {}

    static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        // Handle the main-hand click only, so one click never triggers two transfers.
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!(event.getTarget() instanceof Player giver)) {
            return;
        }
        Player taker = event.getEntity();
        if (taker == giver || taker.isSpectator() || !SharingState.isOffering(giver)) {
            return;
        }

        boolean clientSide = taker.level().isClientSide();
        // On the client this is only a prediction (for the hand swing); the server decides.
        boolean accepted = clientSide ? hasRoomFor(taker, giver.getMainHandItem()) : transfer(taker, giver);
        if (!accepted) {
            return;
        }

        // Swing the hand on the client; the swing packet then shows it to everyone else.
        //? if >=1.21.11 {
        /*event.setCancellationResult(InteractionResult.SUCCESS);
        *///?} else {
        event.setCancellationResult(InteractionResult.sidedSuccess(clientSide));
        //?}
        event.setCanceled(true);
    }

    private static boolean hasRoomFor(Player taker, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (taker.getMainHandItem().isEmpty()) {
            return true;
        }
        Inventory inventory = taker.getInventory();
        return inventory.getFreeSlot() >= 0 || inventory.getSlotWithRemainingSpace(stack) >= 0;
    }

    private static boolean transfer(Player taker, Player giver) {
        ItemStack offered = giver.getMainHandItem();
        if (!hasRoomFor(taker, offered)) {
            return false;
        }

        if (taker.getMainHandItem().isEmpty()) {
            taker.setItemInHand(InteractionHand.MAIN_HAND, offered.copy());
            giver.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            clearOffer(giver);
            return true;
        }

        Inventory inventory = taker.getInventory();
        int before = countMatching(inventory, offered);
        ItemStack moving = offered.copy();
        inventory.add(moving);
        // Creative inventories can discard the remainder, so the copy's count is not reliable.
        int remaining = GiftTransfer.remaining(offered.getCount(), before, countMatching(inventory, offered));
        if (remaining == offered.getCount()) {
            return false;
        }
        if (remaining == 0) {
            giver.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            clearOffer(giver);
        } else {
            offered.shrink(offered.getCount() - remaining);
        }
        return true;
    }

    private static int countMatching(Inventory inventory, ItemStack offered) {
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (ItemStack.isSameItemSameComponents(stack, offered)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void clearOffer(Player giver) {
        if (giver instanceof ServerPlayer serverPlayer) {
            SharingState.update(serverPlayer, false, false);
        }
    }
}
