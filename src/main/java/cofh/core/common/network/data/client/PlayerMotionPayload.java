package cofh.core.common.network.data.client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record PlayerMotionPayload(double motionX, double motionY, double motionZ) implements CustomPacketPayload {

    public static final Type<PlayerMotionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "player_motion_packet"));

    public static final StreamCodec<FriendlyByteBuf, PlayerMotionPayload> STREAM_CODEC = StreamCodec.ofMember(PlayerMotionPayload::write, PlayerMotionPayload::new);

    public PlayerMotionPayload(final FriendlyByteBuf buf) {

        this(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeDouble(motionX);
        buf.writeDouble(motionY);
        buf.writeDouble(motionZ);
    }

    @Override
    public Type<PlayerMotionPayload> type() {

        return TYPE;
    }

}
