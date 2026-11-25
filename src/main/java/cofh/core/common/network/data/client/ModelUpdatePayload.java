package cofh.core.common.network.data.client;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record ModelUpdatePayload(BlockPos pos) implements CustomPacketPayload {

    public static final Type<ModelUpdatePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "model_update_packet"));

    public static final StreamCodec<FriendlyByteBuf, ModelUpdatePayload> STREAM_CODEC = StreamCodec.ofMember(ModelUpdatePayload::write, ModelUpdatePayload::new);

    public ModelUpdatePayload(final FriendlyByteBuf buf) {

        this(buf.readBlockPos());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
    }

    @Override
    public Type<ModelUpdatePayload> type() {

        return TYPE;
    }

}
