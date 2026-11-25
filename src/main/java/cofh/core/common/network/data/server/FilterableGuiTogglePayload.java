package cofh.core.common.network.data.server;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record FilterableGuiTogglePayload(int holderType, int entityId, BlockPos pos,
                                         byte mode) implements CustomPacketPayload {

    public static final Type<FilterableGuiTogglePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "filterable_gui_toggle_packet"));

    public static final StreamCodec<FriendlyByteBuf, FilterableGuiTogglePayload> STREAM_CODEC = StreamCodec.ofMember(FilterableGuiTogglePayload::write, FilterableGuiTogglePayload::new);

    public FilterableGuiTogglePayload(final FriendlyByteBuf buf) {

        this(buf.readVarInt(), buf.readVarInt(), buf.readBlockPos(), buf.readByte());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeVarInt(holderType);
        buf.writeVarInt(entityId);
        buf.writeBlockPos(pos);
        buf.writeByte(mode);
    }

    @Override
    public Type<FilterableGuiTogglePayload> type() {

        return TYPE;
    }

}
