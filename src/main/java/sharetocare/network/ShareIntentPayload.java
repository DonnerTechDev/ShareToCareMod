package sharetocare.network;

import sharetocare.ShareToCare;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "I am holding / released the Share key". */
public record ShareIntentPayload(boolean sharing) implements CustomPacketPayload {
    public static final Type<ShareIntentPayload> TYPE = new Type<>(ShareToCare.id("share_intent"));

    public static final StreamCodec<ByteBuf, ShareIntentPayload> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(ShareIntentPayload::new, ShareIntentPayload::sharing);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
