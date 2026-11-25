package cofh.core.common.network.packet.client;

import cofh.core.common.network.data.client.EffectAddedPayload;
import cofh.core.util.ProxyUtils;
import cofh.lib.util.Utils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static cofh.lib.util.Utils.getRegistryName;

public class EffectAddedPacket {

    public static final EffectAddedPacket INSTANCE = new EffectAddedPacket();

    public static EffectAddedPacket get() {

        return INSTANCE;
    }

    public void handle(final EffectAddedPayload payload, final IPayloadContext context) {

        context.enqueueWork(() -> {
            int id = payload.entityId();
            var effectType = BuiltInRegistries.MOB_EFFECT.getHolder(payload.effect());
            int effectDur = payload.duration();

            if (effectType.isEmpty()) {
                return;
            }
            Level level = ProxyUtils.getClientWorld();
            if (level == null) {
                return;
            }
            Entity entity = level.getEntity(id);
            if (entity instanceof LivingEntity living && !entity.equals(ProxyUtils.getClientPlayer())) {
                living.forceAddEffect(new MobEffectInstance(effectType.get(), effectDur), null);
            }
        });
    }

    public static void sendToClient(LivingEntity entity, MobEffectInstance effect) {

        if (entity == null || effect == null) {
            return;
        }
        Utils.sendToPlayersNear(entity, new EffectAddedPayload(entity.getId(), getRegistryName(effect.getEffect().value()), effect.getDuration()));

    }

    public static void sendToClient(LivingEntity entity, MobEffectInstance effect, Player player) {

        if (entity == null || effect == null) {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new EffectAddedPayload(entity.getId(), getRegistryName(effect.getEffect().value()), effect.getDuration()));
        }
    }

}
