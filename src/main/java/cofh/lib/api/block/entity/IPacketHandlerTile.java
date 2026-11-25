package cofh.lib.api.block.entity;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;

public interface IPacketHandlerTile extends ITileLocation {

    // CONFIG
    default FriendlyByteBuf getConfigPacket(FriendlyByteBuf buffer) {

        return buffer;
    }

    default void handleConfigPacket(FriendlyByteBuf buffer) {

    }

    // CONTROL
    default RegistryFriendlyByteBuf getControlPacket(RegistryFriendlyByteBuf buffer) {

        return buffer;
    }

    default void handleControlPacket(RegistryFriendlyByteBuf buffer) {

    }

    // GUI
    default RegistryFriendlyByteBuf getGuiPacket(RegistryFriendlyByteBuf buffer) {

        return buffer;
    }

    default void handleGuiPacket(RegistryFriendlyByteBuf buffer) {

    }

    // REDSTONE
    default FriendlyByteBuf getRedstonePacket(FriendlyByteBuf buffer) {

        return buffer;
    }

    default void handleRedstonePacket(FriendlyByteBuf buffer) {

    }

    // STATE
    default RegistryFriendlyByteBuf getStatePacket(RegistryFriendlyByteBuf buffer) {

        return buffer;
    }

    default void handleStatePacket(RegistryFriendlyByteBuf buffer) {

    }

    // RENDER
    default RegistryFriendlyByteBuf getRenderPacket(RegistryFriendlyByteBuf buffer) {

        return buffer;
    }

    default void handleRenderPacket(RegistryFriendlyByteBuf buffer) {

    }

}
