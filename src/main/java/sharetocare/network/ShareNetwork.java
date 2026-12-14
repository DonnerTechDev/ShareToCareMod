package sharetocare.network;

import sharetocare.SharingState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Payload registration. Handlers run on the main thread (the NeoForge default).
 * Both handlers only touch common classes, so this is safe to load on a dedicated server.
 */
public final class ShareNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private ShareNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(ShareIntentPayload.TYPE, ShareIntentPayload.STREAM_CODEC, ShareNetwork::handleIntent);
        registrar.playToClient(SharingStatePayload.TYPE, SharingStatePayload.STREAM_CODEC, ShareNetwork::handleState);
    }

    private static void handleIntent(ShareIntentPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            // Never trust the client: it may only offer when the server agrees it can.
            boolean allowed = payload.sharing() && SharingState.canShare(player);
            SharingState.update(player, allowed, true);
        }
    }

    private static void handleState(SharingStatePayload payload, IPayloadContext context) {
        Entity entity = context.player().level().getEntity(payload.entityId());
        if (entity instanceof Player player) {
            SharingState.setLocal(player, payload.sharing());
        }
    }
}
