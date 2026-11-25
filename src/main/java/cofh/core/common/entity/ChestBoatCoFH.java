package cofh.core.common.entity;

import cofh.core.init.CoreEnchantments;
import cofh.lib.util.helpers.EnchantmentData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

public class ChestBoatCoFH extends ChestBoat implements IOnPlaced {

    protected ItemEnchantments enchantments = ItemEnchantments.EMPTY;

    public ChestBoatCoFH(EntityType<? extends Boat> type, Level worldIn) {

        super(type, worldIn);
    }

    public ChestBoatCoFH(Supplier<EntityType<? extends Boat>> type, Level worldIn, double posX, double posY, double posZ) {

        this(type.get(), worldIn);
        this.setPos(posX, posY, posZ);
        this.xo = posX;
        this.yo = posY;
        this.zo = posZ;
    }

    public ChestBoatCoFH onPlaced(ItemStack stack) {

        this.enchantments = stack.getEnchantments();
        return this;
    }

    protected float getHoldingMod(ItemEnchantments enchantments) {

        return CoreEnchantments.getHoldingModifier(enchantments);
    }

    public ItemStack createItemStackTag(ItemStack stack) {

        if (this.hasCustomName()) {
            stack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
        }
        if (!this.enchantments.isEmpty()) {
            stack.set(DataComponents.ENCHANTMENTS, enchantments);
        }
        return stack;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {

        super.readAdditionalSaveData(compound);

        enchantments = EnchantmentData.read(registryAccess(), compound);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {

        super.addAdditionalSaveData(compound);

        EnchantmentData.write(registryAccess(), compound, enchantments);
    }

    @Override
    public void destroy(DamageSource source) {

        this.remove(RemovalReason.KILLED);
        if (this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            ItemStack stack = createItemStackTag(getPickResult());
            this.spawnAtLocation(stack);
        }
    }

}
