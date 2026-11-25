package cofh.core.common.network.data.server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record ItemModeChangePayload(boolean decr) implements CustomPacketPayload {

    public static final Type<ItemModeChangePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "item_mode_change_packet"));

    public static final StreamCodec<FriendlyByteBuf, ItemModeChangePayload> STREAM_CODEC = StreamCodec.ofMember(ItemModeChangePayload::write, ItemModeChangePayload::new);

    public ItemModeChangePayload(final FriendlyByteBuf buf) {

        this(buf.readBoolean());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBoolean(decr);
    }

    @Override
    public Type<ItemModeChangePayload> type() {

        return TYPE;
    }

}
