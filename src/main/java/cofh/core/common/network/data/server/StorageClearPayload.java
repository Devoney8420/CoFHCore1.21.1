package cofh.core.common.network.data.server;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public record StorageClearPayload(BlockPos pos, int storageType, int index) implements CustomPacketPayload {

    public static final Type<StorageClearPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "storage_clear_packet"));

    public static final StreamCodec<FriendlyByteBuf, StorageClearPayload> STREAM_CODEC = StreamCodec.ofMember(StorageClearPayload::write, StorageClearPayload::new);

    public StorageClearPayload(final FriendlyByteBuf buf) {

        this(buf.readBlockPos(), buf.readInt(), buf.readInt());
    }

    private void write(FriendlyByteBuf buf) {

        buf.writeBlockPos(pos);
        buf.writeInt(storageType);
        buf.writeInt(index);
    }

    @Override
    public Type<StorageClearPayload> type() {

        return TYPE;
    }

}
