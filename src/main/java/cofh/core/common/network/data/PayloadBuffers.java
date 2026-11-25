package cofh.core.common.network.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;

public final class PayloadBuffers {

    private PayloadBuffers() {
    }

    public static FriendlyByteBuf readRemaining(FriendlyByteBuf input) {

        if (input instanceof RegistryFriendlyByteBuf registryInput) {
            return readRemaining(registryInput);
        }
        return new FriendlyByteBuf(copyRemaining(input));
    }

    public static RegistryFriendlyByteBuf readRemaining(RegistryFriendlyByteBuf input) {

        return new RegistryFriendlyByteBuf(copyRemaining(input), input.registryAccess(), input.getConnectionType());
    }

    private static ByteBuf copyRemaining(FriendlyByteBuf input) {

        byte[] bytes = new byte[input.readableBytes()];
        input.readBytes(bytes);
        return Unpooled.wrappedBuffer(bytes);
    }
}
