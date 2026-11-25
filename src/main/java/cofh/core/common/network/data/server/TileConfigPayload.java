package cofh.core.common.network.data.server;

import cofh.core.common.network.data.PayloadBuffers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record TileConfigPayload(BlockPos pos, FriendlyByteBuf buf) implements CustomPacketPayload {

    public static final Type<TileConfigPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "tile_config_packet"));

    public static final StreamCodec<FriendlyByteBuf, TileConfigPayload> STREAM_CODEC = StreamCodec.ofMember(TileConfigPayload::write, TileConfigPayload::new);

    public TileConfigPayload(final FriendlyByteBuf buf) {

        this(buf.readBlockPos(), PayloadBuffers.readRemaining(buf));
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
        buf.writeBytes(this.buf, this.buf.readerIndex(), this.buf.readableBytes());
    }

    @Override
    public Type<TileConfigPayload> type() {

        return TYPE;
    }

}
