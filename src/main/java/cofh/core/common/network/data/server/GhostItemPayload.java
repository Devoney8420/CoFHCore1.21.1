package cofh.core.common.network.data.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record GhostItemPayload(int slotNumber, ItemStack stack, int count) implements CustomPacketPayload {

    public static final Type<GhostItemPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "ghost_item_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GhostItemPayload> STREAM_CODEC = StreamCodec.ofMember(GhostItemPayload::write, GhostItemPayload::new);

    public GhostItemPayload(final RegistryFriendlyByteBuf buf) {

        this(buf.readInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readInt());
    }

    private void write(RegistryFriendlyByteBuf buf) {

        buf.writeInt(slotNumber);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
        buf.writeInt(count);
    }

    @Override
    public Type<GhostItemPayload> type() {

        return TYPE;
    }

}
