package cofh.core.common.network.data.client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record EffectRemovedPayload(int entityId, ResourceLocation effect) implements CustomPacketPayload {

    public static final Type<EffectRemovedPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "effect_removed_packet"));

    public static final StreamCodec<FriendlyByteBuf, EffectRemovedPayload> STREAM_CODEC = StreamCodec.ofMember(EffectRemovedPayload::write, EffectRemovedPayload::new);

    public EffectRemovedPayload(final FriendlyByteBuf buf) {

        this(buf.readVarInt(), buf.readResourceLocation());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeVarInt(entityId);
        buf.writeResourceLocation(effect);
    }

    @Override
    public Type<EffectRemovedPayload> type() {

        return TYPE;
    }

}
