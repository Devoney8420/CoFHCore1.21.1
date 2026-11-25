package cofh.core.common.network.data.client;

import cofh.core.common.network.data.PayloadBuffers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record TileControlPayload(BlockPos pos, RegistryFriendlyByteBuf buf) implements CustomPacketPayload {

    public static final Type<TileControlPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "tile_control_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TileControlPayload> STREAM_CODEC = StreamCodec.ofMember(TileControlPayload::write, TileControlPayload::new);

    public TileControlPayload(final RegistryFriendlyByteBuf buf) {

        this(buf.readBlockPos(), PayloadBuffers.readRemaining(buf));
    }

    private void write(RegistryFriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
        buf.writeBytes(this.buf, this.buf.readerIndex(), this.buf.readableBytes());
    }

    @Override
    public Type<TileControlPayload> type() {

        return TYPE;
    }

}
