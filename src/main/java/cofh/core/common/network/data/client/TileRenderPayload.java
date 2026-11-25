package cofh.core.common.network.data.client;

import cofh.core.common.network.data.PayloadBuffers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record TileRenderPayload(BlockPos pos, RegistryFriendlyByteBuf buf) implements CustomPacketPayload {

    public static final Type<TileRenderPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "tile_render_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TileRenderPayload> STREAM_CODEC = StreamCodec.ofMember(TileRenderPayload::write, TileRenderPayload::new);

    public TileRenderPayload(final RegistryFriendlyByteBuf buf) {

        this(buf.readBlockPos(), PayloadBuffers.readRemaining(buf));
    }

    private void write(RegistryFriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
        buf.writeBytes(this.buf, this.buf.readerIndex(), this.buf.readableBytes());
    }

    @Override
    public Type<TileRenderPayload> type() {

        return TYPE;
    }

}
