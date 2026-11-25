package cofh.core.common.network.data.server;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record ClaimXPPayload(BlockPos pos) implements CustomPacketPayload {

    public static final Type<ClaimXPPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "claim_xp_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClaimXPPayload> STREAM_CODEC = StreamCodec.ofMember(ClaimXPPayload::write, ClaimXPPayload::new);

    public ClaimXPPayload(final FriendlyByteBuf buf) {

        this(buf.readBlockPos());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
    }

    @Override
    public Type<ClaimXPPayload> type() {

        return TYPE;
    }

}
