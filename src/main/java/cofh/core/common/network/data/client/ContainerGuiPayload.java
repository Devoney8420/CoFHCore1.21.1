package cofh.core.common.network.data.client;

import cofh.core.common.network.data.PayloadBuffers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record ContainerGuiPayload(RegistryFriendlyByteBuf buf) implements CustomPacketPayload {

    public static final Type<ContainerGuiPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "container_gui_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ContainerGuiPayload> STREAM_CODEC =
            StreamCodec.ofMember(ContainerGuiPayload::write, buf -> new ContainerGuiPayload(PayloadBuffers.readRemaining(buf)));

    public ContainerGuiPayload(final RegistryFriendlyByteBuf buf) {

        this.buf = buf;
    }

    private void write(RegistryFriendlyByteBuf buf) {

        buf.writeBytes(this.buf, this.buf.readerIndex(), this.buf.readableBytes());
    }

    @Override
    public Type<ContainerGuiPayload> type() {

        return TYPE;
    }

}
