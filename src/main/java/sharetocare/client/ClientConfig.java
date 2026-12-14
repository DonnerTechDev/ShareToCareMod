package sharetocare.client;

import net.neoforged.neoforge.common.ModConfigSpec;

final class ClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    static final ModConfigSpec.BooleanValue TOGGLE_SHARING = BUILDER
            .comment("Press the share key once to offer and again to stop, instead of holding it.")
            .translation("config.share_to_care.toggleSharing")
            .define("toggleSharing", false);
    static final ModConfigSpec SPEC = BUILDER.build();

    private ClientConfig() {}
}
