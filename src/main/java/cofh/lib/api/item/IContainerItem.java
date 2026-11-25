package cofh.lib.api.item;

import cofh.core.common.item.IAugmentableItem;
import cofh.lib.api.ContainerType;
import cofh.lib.util.Utils;
import net.minecraft.world.item.ItemStack;

import static cofh.core.init.CoreEnchantments.getHoldingLevel;
import static cofh.core.util.helpers.AugmentableHelper.getPropertyWithDefault;
import static cofh.lib.util.constants.NBTTags.*;

/**
 * Marker interface for anything that supports the "Holding" enchantment. Can also be done via the Enchantable capability, but this is way less overhead.
 */
public interface IContainerItem {

    default int getMaxStored(ItemStack container, int amount) {

        int holding = getHoldingLevel(container);
        return Utils.getEnchantedCapacity(amount, holding);
    }

    default boolean isCreative(ItemStack stack, ContainerType type) {

        if (stack.getItem() instanceof IAugmentableItem) {
            return switch (type) {
                case ENERGY -> getPropertyWithDefault(stack, TAG_AUGMENT_RF_CREATIVE, 0.0F) > 0;
                case FLUID -> getPropertyWithDefault(stack, TAG_AUGMENT_FLUID_CREATIVE, 0.0F) > 0;
                case ITEM -> getPropertyWithDefault(stack, TAG_AUGMENT_ITEM_CREATIVE, 0.0F) > 0;
                case EXPERIENCE -> false;
            };
        }
        return false;
    }

}
