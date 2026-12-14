package sharetocare;

import sharetocare.network.SharingStatePayload;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Whether a player is currently holding out the item in their main hand.
 *
 * <p>The flag lives in a NeoForge data attachment. It is deliberately not saved to disk and not
 * copied on respawn: it only mirrors a key that is being held, so it must start as {@code false}.
 * The server is the authority and pushes the value to the player and to everyone tracking them
 * with {@link SharingStatePayload}. Our own payload is used instead of the built-in attachment sync
 * because that API only exists in later 21.1.x builds, and keeping one path for every Minecraft
 * version also keeps the client-side prediction in {@code ShareKey} simple.
 */
public final class SharingState {
    static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ShareToCare.MOD_ID);

    public static final Supplier<AttachmentType<Boolean>> SHARING =
            ATTACHMENT_TYPES.register("sharing", () -> AttachmentType.builder(() -> Boolean.FALSE).build());

    private SharingState() {}

    /** The raw flag, without checking whether the player is still able to offer anything. */
    public static boolean isFlagged(Player player) {
        return player.hasData(SHARING) && player.getData(SHARING);
    }

    /** Conditions under which offering makes sense: something in the main hand and nothing else going on. */
    public static boolean canShare(Player player) {
        return player.isAlive()
                && !player.isSpectator()
                && !player.isUsingItem()
                && !player.isSprinting()
                && !player.getMainHandItem().isEmpty();
    }

    /** What every check (interaction, rendering, crosshair) actually uses. */
    public static boolean isOffering(Player player) {
        return isFlagged(player) && canShare(player);
    }

    /** Client-side only: store a value received from the server or predicted locally. */
    public static void setLocal(Player player, boolean sharing) {
        player.setData(SHARING, sharing);
    }

    /**
     * Server-side: change the flag and tell the clients that need to know.
     *
     * @param echoToSelf send the value back to the player even if it did not change, so a client
     *                   whose request was rejected drops its local prediction
     */
    public static void update(ServerPlayer player, boolean sharing, boolean echoToSelf) {
        SharingStatePayload payload = new SharingStatePayload(player.getId(), sharing);
        if (isFlagged(player) != sharing) {
            player.setData(SHARING, sharing);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload);
        } else if (echoToSelf) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    /** Drop the offer on the server as soon as it stops being possible (item gone, sprinting, eating...). */
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && isFlagged(player) && !canShare(player)) {
            update(player, false, false);
        }
    }

    /** A player who starts seeing someone mid-offer needs the current value. */
    static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof Player target
                && isFlagged(target)
                && event.getEntity() instanceof ServerPlayer watcher) {
            PacketDistributor.sendToPlayer(watcher, new SharingStatePayload(target.getId(), true));
        }
    }

    /**
     * The client gets a brand-new local player entity on a dimension change, while the server keeps
     * the old one; reset so both start from "not sharing". If the key is still held, the client
     * simply asks again.
     */
    static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isFlagged(player)) {
            update(player, false, false);
        }
    }
}
