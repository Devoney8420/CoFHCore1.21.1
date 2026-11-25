package cofh.core.common.network.data.server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public class ItemLeftClickPayload implements CustomPacketPayload {

    public static final Type<ItemLeftClickPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "item_left_click_packet"));

    public ItemLeftClickPayload() {

    }

    public static final StreamCodec<FriendlyByteBuf, ItemLeftClickPayload> STREAM_CODEC = StreamCodec.ofMember(ItemLeftClickPayload::write, ItemLeftClickPayload::new);

    public ItemLeftClickPayload(final FriendlyByteBuf buf) {

    }

    private void write(FriendlyByteBuf buf) {

    }

    @Override
    public Type<ItemLeftClickPayload> type() {

        return TYPE;
    }

}
