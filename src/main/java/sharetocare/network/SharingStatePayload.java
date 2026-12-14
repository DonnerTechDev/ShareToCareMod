package sharetocare.network;

import sharetocare.ShareToCare;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: the authoritative sharing flag of one player entity. */
public record SharingStatePayload(int entityId, boolean sharing) implements CustomPacketPayload {
    public static final Type<SharingStatePayload> TYPE = new Type<>(ShareToCare.id("sharing_state"));

    public static final StreamCodec<ByteBuf, SharingStatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SharingStatePayload::entityId,
            ByteBufCodecs.BOOL, SharingStatePayload::sharing,
            SharingStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
