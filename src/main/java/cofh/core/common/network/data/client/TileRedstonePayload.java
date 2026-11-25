package cofh.core.common.network.data.client;

import cofh.core.common.network.data.PayloadBuffers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record TileRedstonePayload(BlockPos pos, FriendlyByteBuf buf) implements CustomPacketPayload {

    public static final Type<TileRedstonePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "tile_redstone_packet"));

    public static final StreamCodec<FriendlyByteBuf, TileRedstonePayload> STREAM_CODEC = StreamCodec.ofMember(TileRedstonePayload::write, TileRedstonePayload::new);

    public TileRedstonePayload(final FriendlyByteBuf buf) {

        this(buf.readBlockPos(), PayloadBuffers.readRemaining(buf));
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
        buf.writeBytes(this.buf, this.buf.readerIndex(), this.buf.readableBytes());
    }

    @Override
    public Type<TileRedstonePayload> type() {

        return TYPE;
    }

}
