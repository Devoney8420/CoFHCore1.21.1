package cofh.core.common.network.data.server;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record SideConfigPayload(BlockPos pos, byte[] sides) implements CustomPacketPayload {

    public static final Type<SideConfigPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "side_config_packet"));

    public static final StreamCodec<FriendlyByteBuf, SideConfigPayload> STREAM_CODEC = StreamCodec.ofMember(SideConfigPayload::write, SideConfigPayload::new);

    public SideConfigPayload(final FriendlyByteBuf buf) {

        this(buf.readBlockPos(), buf.readByteArray(6));
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
        buf.writeByteArray(sides);
    }

    @Override
    public Type<SideConfigPayload> type() {

        return TYPE;
    }

}
