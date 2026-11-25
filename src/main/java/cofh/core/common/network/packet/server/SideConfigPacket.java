package cofh.core.common.network.packet.server;

import cofh.core.common.network.data.server.SideConfigPayload;
import cofh.core.util.control.IReconfigurableTile;
import cofh.lib.api.control.IReconfigurable.SideConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SideConfigPacket {

    public static final SideConfigPacket INSTANCE = new SideConfigPacket();

    public static SideConfigPacket get() {

        return INSTANCE;
    }

    public void handle(final SideConfigPayload payload, final IPayloadContext context) {

        context.enqueueWork(() -> {
            Player player = context.player();

            Level world = player.level();
            if (!world.isLoaded(payload.pos())) {
                return;
            }
            BlockEntity tile = world.getBlockEntity(payload.pos());
            if (tile instanceof IReconfigurableTile reconfigurableTile) {
                byte[] bSides = payload.sides();
                if (bSides.length != 6) {
                    return;
                }
                SideConfig[] sides = new SideConfig[6];
                for (int i = 0; i < sides.length; ++i) {
                    int side = Byte.toUnsignedInt(bSides[i]);
                    if (side >= SideConfig.VALUES.length) {
                        return;
                    }
                    sides[i] = SideConfig.VALUES[side];
                }
                reconfigurableTile.reconfigControl().setSideConfig(sides);
            }
        });
    }

    public static void sendToServer(IReconfigurableTile tile) {

        if (tile == null) {
            return;
        }
        byte[] bSides = new byte[6];
        for (int i = 0; i < 6; ++i) {
            bSides[i] = (byte) tile.reconfigControl().getSideConfig()[i].ordinal();
        }
        PacketDistributor.sendToServer(new SideConfigPayload(tile.pos(), bSides));
    }

}
