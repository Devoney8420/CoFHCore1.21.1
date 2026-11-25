package cofh.lib.common.item;

import cofh.core.util.helpers.ArcheryHelper;
import cofh.lib.api.item.ICoFHItem;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

import static cofh.lib.util.Utils.getItemEnchantmentLevel;

public class ArrowItemCoFH extends ArrowItem implements ICoFHItem {

    protected final IArrowFactory<? extends AbstractArrow> factory;
    protected boolean infinitySupport = false;

    public ArrowItemCoFH(IArrowFactory<? extends AbstractArrow> factory, Properties builder) {

        super(builder);
        this.factory = factory;

        DispenserBlock.registerProjectileBehavior(this);
    }

    public ArrowItemCoFH setInfinitySupport(boolean infinitySupport) {

        this.infinitySupport = infinitySupport;
        return this;
    }

    @Override
    public AbstractArrow createArrow(Level worldIn, ItemStack stack, LivingEntity shooter, ItemStack weapon) {

        return ArcheryHelper.applyWeaponToArrow(worldIn, factory.createArrow(worldIn, shooter), weapon);
    }

    @Override
    public boolean isInfinite(ItemStack stack, ItemStack bow, LivingEntity player) {

        return infinitySupport && getItemEnchantmentLevel(Enchantments.INFINITY, bow) > 0 || super.isInfinite(stack, bow, player);
    }

    // region DISPLAY
    protected String modId = "";

    @Override
    public ArrowItemCoFH setModId(String modId) {

        this.modId = modId;
        return this;
    }

    @Override
    public String getCreatorModId(ItemStack itemStack) {

        return modId == null || modId.isEmpty() ? super.getCreatorModId(itemStack) : modId;
    }
    // endregion

    // region FACTORY
    public interface IArrowFactory<T extends AbstractArrow> {

        T createArrow(Level world, LivingEntity living);

        T createArrow(Level world, double posX, double posY, double posZ);

    }
    // endregion

    // region DISPENSER BEHAVIOR
    @Override
    public Projectile asProjectile(Level worldIn, Position position, ItemStack stackIn, Direction direction) {

        ArrowItemCoFH arrowItem = ((ArrowItemCoFH) stackIn.getItem());
        AbstractArrow arrow = arrowItem.factory.createArrow(worldIn, position.x(), position.y(), position.z());
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }
    // endregion
}
