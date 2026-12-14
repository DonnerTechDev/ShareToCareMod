package sharetocare.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import sharetocare.ShareToCare;

/**
 * Client entry point; never constructed on a dedicated server.
 *
 * <p>Render hooks listen at {@link EventPriority#LOW} and skip events that were already cancelled,
 * so a mod that takes over the hand, the player model or the crosshair first still wins.
 */
@Mod(value = ShareToCare.MOD_ID, dist = Dist.CLIENT)
public final class ShareToCareClient {
    public ShareToCareClient(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigurationScreen(mod, parent));
        modBus.addListener(ShareToCareClient::registerKeys);
        //? if >=1.21.11 {
        /*modBus.addListener(OfferingArmPose::registerStateModifier);
        *///?}

        IEventBus gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(ShareKey::onClientTick);
        gameBus.addListener(EventPriority.LOW, FirstPersonOffer::onRenderMainHand);
        // Must run even if another mod cancels the off hand, otherwise the pose would not be restored.
        gameBus.addListener(EventPriority.HIGHEST, true, FirstPersonOffer::onRenderOffHand);
        //? if <1.21.11 {
        gameBus.addListener(EventPriority.LOW, OfferingArmPose::onRenderPlayer);
        //?}
        gameBus.addListener(EventPriority.LOW, GiftCrosshair::onRenderLayer);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ShareKey.MAPPING);
    }
}
