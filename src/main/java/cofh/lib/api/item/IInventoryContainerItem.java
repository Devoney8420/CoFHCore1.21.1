package cofh.lib.api.item;

import cofh.lib.common.inventory.SimpleItemInv;
import cofh.lib.util.helpers.MathHelper;
import cofh.lib.util.helpers.StackData;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nonnull;

import static cofh.lib.util.constants.NBTTags.TAG_ITEM_INV;

// TODO: Re-implement if a Holding solution is found.
public interface IInventoryContainerItem { // extends IContainerItem {

    default CompoundTag getInventoryTag(ItemStack container) {

        return container.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(TAG_ITEM_INV);
    }

    default void setInventoryTag(ItemStack container, CompoundTag inventoryTag) {

        CustomData.update(DataComponents.CUSTOM_DATA, container, data -> {
            if (inventoryTag.isEmpty()) {
                data.remove(TAG_ITEM_INV);
            } else {
                data.put(TAG_ITEM_INV, inventoryTag.copy());
            }
        });
        onContainerInventoryChanged(container);
    }

    default void saveContainerInventory(ItemStack container, HolderLookup.Provider registries, SimpleItemInv inventory) {

        setInventoryTag(container, inventory.write(registries, new CompoundTag()));
    }

    default SimpleItemInv getContainerInventory(ItemStack container) {

        return getContainerInventory(container, StackData.builtInRegistries());
    }

    SimpleItemInv getContainerInventory(ItemStack container, HolderLookup.Provider registries);

    int getContainerSlots(ItemStack container);

    void onContainerInventoryChanged(ItemStack container);

    default int getSpace(ItemStack container, int slot) {

        return getSlotLimit(container, slot) - getItemAmount(container, slot);
    }

    default int getScaledItemsStored(ItemStack container, int slot, int scale) {

        return MathHelper.round((double) getItemAmount(container, slot) * scale / getSlotLimit(container, slot));
    }

    default int getItemAmount(ItemStack container, int slot) {

        return getStackInSlot(container, slot).getCount();
    }

    @Nonnull
    default ItemStack getStackInSlot(ItemStack container, int slot) {

        return getContainerInventory(container).getStackInSlot(slot);
    }

    @Nonnull
    default ItemStack insertItem(ItemStack container, int slot, @Nonnull ItemStack stack, boolean simulate) {

        return getContainerInventory(container).insertItem(slot, stack, simulate);
    }

    @Nonnull
    default ItemStack extractItem(ItemStack container, int slot, int amount, boolean simulate) {

        return getContainerInventory(container).extractItem(slot, amount, simulate);
    }

    default int getSlotLimit(ItemStack container, int slot) {

        return getContainerInventory(container).getSlotLimit(slot);
    }

    default boolean isItemValid(ItemStack container, int slot, @Nonnull ItemStack stack) {

        return getContainerInventory(container).isItemValid(slot, stack);
    }

}
