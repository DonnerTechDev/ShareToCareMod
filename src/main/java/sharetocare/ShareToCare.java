package sharetocare;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import sharetocare.network.ShareNetwork;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/**
 * Common entry point (both physical sides).
 *
 * <p>Everything is wired through NeoForge events, so no vanilla code is patched on the
 * server and nothing here can clash with other mods' mixins.
 */
@Mod(ShareToCare.MOD_ID)
public final class ShareToCare {
    public static final String MOD_ID = "share_to_care";

    public ShareToCare(IEventBus modBus) {
        SharingState.ATTACHMENT_TYPES.register(modBus);
        modBus.addListener(ShareNetwork::register);

        IEventBus gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(GiftExchange::onEntityInteract);
        gameBus.addListener(SharingState::onPlayerTick);
        gameBus.addListener(SharingState::onStartTracking);
        gameBus.addListener(SharingState::onChangedDimension);
    }

    //? if >=1.21.11 {
    /*public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
    *///?} else {
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
    //?}
}
