package cofh.core.common.network.data.server;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record RedstoneControlPayload(BlockPos pos, int threshold, byte mode) implements CustomPacketPayload {

    public static final Type<RedstoneControlPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "redstone_control_packet"));

    public static final StreamCodec<FriendlyByteBuf, RedstoneControlPayload> STREAM_CODEC = StreamCodec.ofMember(RedstoneControlPayload::write, RedstoneControlPayload::new);

    public RedstoneControlPayload(final FriendlyByteBuf buf) {

        this(buf.readBlockPos(), buf.readInt(), buf.readByte());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
        buf.writeInt(threshold);
        buf.writeByte(mode);
    }

    @Override
    public Type<RedstoneControlPayload> type() {

        return TYPE;
    }

}
