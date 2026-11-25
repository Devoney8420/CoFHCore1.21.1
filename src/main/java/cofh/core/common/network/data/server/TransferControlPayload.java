package cofh.core.common.network.data.server;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record TransferControlPayload(BlockPos pos, boolean transferIn,
                                     boolean transferOut) implements CustomPacketPayload {

    public static final Type<TransferControlPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "transfer_control_packet"));

    public static final StreamCodec<FriendlyByteBuf, TransferControlPayload> STREAM_CODEC = StreamCodec.ofMember(TransferControlPayload::write, TransferControlPayload::new);

    public TransferControlPayload(final FriendlyByteBuf buf) {

        this(buf.readBlockPos(), buf.readBoolean(), buf.readBoolean());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
        buf.writeBoolean(transferIn);
        buf.writeBoolean(transferOut);
    }

    @Override
    public Type<TransferControlPayload> type() {

        return TYPE;
    }

}
