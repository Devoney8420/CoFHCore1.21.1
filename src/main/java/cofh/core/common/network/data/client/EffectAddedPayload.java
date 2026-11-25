package cofh.core.common.network.data.client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record EffectAddedPayload(int entityId, ResourceLocation effect, int duration) implements CustomPacketPayload {

    public static final Type<EffectAddedPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "effect_added_packet"));

    public static final StreamCodec<FriendlyByteBuf, EffectAddedPayload> STREAM_CODEC = StreamCodec.ofMember(EffectAddedPayload::write, EffectAddedPayload::new);

    public EffectAddedPayload(final FriendlyByteBuf buf) {

        this(buf.readVarInt(), buf.readResourceLocation(), buf.readInt());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeVarInt(entityId);
        buf.writeResourceLocation(effect);
        buf.writeInt(duration);
    }

    @Override
    public Type<EffectAddedPayload> type() {

        return TYPE;
    }

}
