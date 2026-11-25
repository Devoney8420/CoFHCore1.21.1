package cofh.core.common.network.data.server;

import cofh.core.common.network.data.PayloadBuffers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record ContainerConfigPayload(FriendlyByteBuf buf) implements CustomPacketPayload {

    public static final Type<ContainerConfigPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "container_config_packet"));

    public static final StreamCodec<FriendlyByteBuf, ContainerConfigPayload> STREAM_CODEC =
            StreamCodec.ofMember(ContainerConfigPayload::write, buf -> new ContainerConfigPayload(PayloadBuffers.readRemaining(buf)));

    public ContainerConfigPayload(final FriendlyByteBuf buf) {

        this.buf = buf;
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBytes(this.buf, this.buf.readerIndex(), this.buf.readableBytes());
    }

    @Override
    public Type<ContainerConfigPayload> type() {

        return TYPE;
    }

}
