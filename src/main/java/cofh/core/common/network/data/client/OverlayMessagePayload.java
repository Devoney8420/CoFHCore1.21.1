package cofh.core.common.network.data.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record OverlayMessagePayload(Component message) implements CustomPacketPayload {

    public static final Type<OverlayMessagePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "overlay_message_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OverlayMessagePayload> STREAM_CODEC =
            ComponentSerialization.TRUSTED_STREAM_CODEC.map(OverlayMessagePayload::new, OverlayMessagePayload::message);

    @Override
    public Type<OverlayMessagePayload> type() {

        return TYPE;
    }

}
