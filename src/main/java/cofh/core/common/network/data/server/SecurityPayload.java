package cofh.core.common.network.data.server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record SecurityPayload(byte mode) implements CustomPacketPayload {

    public static final Type<SecurityPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "security_packet"));

    public static final StreamCodec<FriendlyByteBuf, SecurityPayload> STREAM_CODEC = StreamCodec.ofMember(SecurityPayload::write, SecurityPayload::new);

    public SecurityPayload(final FriendlyByteBuf buf) {

        this(buf.readByte());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeByte(mode);
    }

    @Override
    public Type<SecurityPayload> type() {

        return TYPE;
    }

}
