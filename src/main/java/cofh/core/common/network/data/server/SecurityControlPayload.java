package cofh.core.common.network.data.server;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record SecurityControlPayload(BlockPos pos, byte mode) implements CustomPacketPayload {

    public static final Type<SecurityControlPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "security_control_packet"));

    public static final StreamCodec<FriendlyByteBuf, SecurityControlPayload> STREAM_CODEC = StreamCodec.ofMember(SecurityControlPayload::write, SecurityControlPayload::new);

    public SecurityControlPayload(final FriendlyByteBuf buf) {

        this(buf.readBlockPos(), buf.readByte());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
        buf.writeByte(mode);
    }

    @Override
    public Type<SecurityControlPayload> type() {

        return TYPE;
    }

}
