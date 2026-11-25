package cofh.lib.api.item;

import cofh.lib.util.helpers.MathHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import static cofh.lib.api.ContainerType.ENERGY;
import static cofh.lib.util.constants.NBTTags.TAG_ENERGY;

/**
 * Implement this interface on Item classes that support external manipulation of their internal energy storage.
 * <p>
 * Energy data is stored on the containing ItemStack.
 *
 * @author King Lemming
 */
public interface IEnergyContainerItem extends IContainerItem {

    default CompoundTag getOrCreateEnergyTag(ItemStack container) {

        return container.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    default void writeEnergyTag(ItemStack container, CompoundTag tag) {

        container.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    default int getSpace(ItemStack container) {

        return getMaxEnergyStored(container) - getEnergyStored(container);
    }

    default int getScaledEnergyStored(ItemStack container, int scale) {

        return MathHelper.round((double) getEnergyStored(container) * scale / getMaxEnergyStored(container));
    }

    /**
     * Get the amount of energy currently stored in the container item.
     */
    default int getEnergyStored(ItemStack container) {

        CompoundTag tag = getOrCreateEnergyTag(container);
        return Math.min(tag.getInt(TAG_ENERGY), getMaxEnergyStored(container));
    }

    int getExtract(ItemStack container);

    int getReceive(ItemStack container);

    /**
     * Get the max amount of energy that can be stored in the container item.
     */
    int getMaxEnergyStored(ItemStack container);

    default void setEnergyStored(ItemStack container, int energy) {

        CompoundTag tag = getOrCreateEnergyTag(container);
        tag.putInt(TAG_ENERGY, MathHelper.clamp(energy, 0, getMaxEnergyStored(container)));
        writeEnergyTag(container, tag);
    }

    /**
     * Adds energy to a container item. Returns the quantity of energy that was accepted. This should always return 0
     * if the item cannot be externally charged.
     *
     * @param container  ItemStack to be charged.
     * @param maxReceive Maximum amount of energy to be sent into the item.
     * @param simulate   If TRUE, the charge will only be simulated.
     * @return Amount of energy that was (or would have been, if simulated) received by the item.
     */
    default int receiveEnergy(ItemStack container, int maxReceive, boolean simulate) {

        if (maxReceive <= 0 || isCreative(container, ENERGY)) {
            return 0;
        }
        CompoundTag tag = getOrCreateEnergyTag(container);
        int stored = Math.min(tag.getInt(TAG_ENERGY), getMaxEnergyStored(container));
        int receive = Math.min(Math.min(maxReceive, getReceive(container)), getSpace(container));

        if (!simulate && receive > 0) {
            stored += receive;
            tag.putInt(TAG_ENERGY, stored);
            writeEnergyTag(container, tag);
        }
        return receive;
    }

    /**
     * Removes energy from a container item. Returns the quantity of energy that was removed. This should always
     * return 0 if the item cannot be externally discharged.
     *
     * @param container  ItemStack to be discharged.
     * @param maxExtract Maximum amount of energy to be extracted from the item.
     * @param simulate   If TRUE, the discharge will only be simulated.
     * @return Amount of energy that was (or would have been, if simulated) extracted from the item.
     */
    default int extractEnergy(ItemStack container, int maxExtract, boolean simulate) {

        if (maxExtract <= 0) {
            return 0;
        }
        if (isCreative(container, ENERGY)) {
            return maxExtract;
        }
        CompoundTag tag = getOrCreateEnergyTag(container);
        int stored = Math.min(tag.getInt(TAG_ENERGY), getMaxEnergyStored(container));
        int extract = Math.min(Math.min(maxExtract, getExtract(container)), stored);

        if (!simulate && extract > 0) {
            stored -= extract;
            tag.putInt(TAG_ENERGY, stored);
            writeEnergyTag(container, tag);
        }
        return extract;
    }

}
