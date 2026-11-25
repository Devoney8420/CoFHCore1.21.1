package cofh.core.util.helpers;

import cofh.core.common.block.EntityBlockCoFH;
import cofh.core.common.item.IAugmentableItem;
import cofh.lib.util.helpers.MathHelper;
import cofh.lib.util.helpers.StackData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static cofh.lib.util.Constants.MAX_AUGMENTS;
import static cofh.lib.util.constants.NBTTags.*;
import static net.minecraft.nbt.Tag.TAG_COMPOUND;

public final class AugmentableHelper {

    private AugmentableHelper() {

    }

    public static boolean isAugmentableItem(ItemStack stack) {

        return !stack.isEmpty() && stack.getItem() instanceof IAugmentableItem;
    }

    public static List<ItemStack> readAugmentsFromItem(ItemStack stack) {

        ListTag augmentTag = getAugmentNBT(stack);
        if (augmentTag.isEmpty()) {
            return Collections.emptyList();
        }
        return getAugments(augmentTag);
    }

    public static void writeAugmentsToItem(ItemStack stack, List<ItemStack> augments) {

        writeAugmentsToItem(stack, convertAugments(augments));
    }

    // region AUGMENTABLE REDIRECTS
    public static List<ItemStack> getAugments(ItemStack augmentable) {

        return !isAugmentableItem(augmentable) ? Collections.emptyList() : ((IAugmentableItem) augmentable.getItem()).getAugments(augmentable);
    }

    public static int getAugmentSlots(ItemStack augmentable) {

        return !isAugmentableItem(augmentable) ? 0 : MathHelper.clamp(((IAugmentableItem) augmentable.getItem()).getAugmentSlots(augmentable), 0, MAX_AUGMENTS);
    }

    public static boolean validAugment(ItemStack augmentable, ItemStack augment, List<ItemStack> augments) {

        return isAugmentableItem(augmentable) && ((IAugmentableItem) augmentable.getItem()).validAugment(augmentable, augment, augments);
    }

    public static void setAugments(ItemStack stack, List<ItemStack> augments) {

        if (!isAugmentableItem(stack)) {
            return;
        }
        ((IAugmentableItem) stack.getItem()).setAugments(stack, augments);
    }
    // endregion

    // region ATTRIBUTES
    public static void setAttribute(CompoundTag subTag, String attribute, float value) {

        subTag.putFloat(attribute, value);
    }

    public static void setAttributeFromAugmentMax(CompoundTag subTag, CompoundTag augmentData, String attribute) {

        float mod = Math.max(getAttributeMod(augmentData, attribute), getAttributeMod(subTag, attribute));
        if (mod > 0.0F) {
            subTag.putFloat(attribute, mod);
        }
    }

    public static void setAttributeFromAugmentAdd(CompoundTag subTag, CompoundTag augmentData, String attribute) {

        float mod = getAttributeMod(augmentData, attribute) + getAttributeMod(subTag, attribute);
        subTag.putFloat(attribute, mod);
    }

    public static void setAttributeFromAugmentString(CompoundTag subTag, CompoundTag augmentData, String attribute) {

        String mod = getAttributeModString(augmentData, attribute);
        if (!mod.isEmpty()) {
            subTag.putString(attribute, mod);
        }
    }

    public static float getAttributeMod(CompoundTag augmentData, String key) {

        return augmentData.getFloat(key);
    }

    public static String getAttributeModString(CompoundTag augmentData, String key) {

        return augmentData.getString(key);
    }

    public static float getAttributeModWithDefault(CompoundTag augmentData, String key, float defaultValue) {

        return augmentData.contains(key) ? augmentData.getFloat(key) : defaultValue;
    }

    public static String getAttributeModWithDefault(CompoundTag augmentData, String key, String defaultValue) {

        return augmentData.contains(key) ? augmentData.getString(key) : defaultValue;
    }

    public static float getPropertyWithDefault(ItemStack container, String key, float defaultValue) {

        return getAttributeModWithDefault(getProperties(container), key, defaultValue);
    }

    public static String getPropertyWithDefault(ItemStack container, String key, String defaultValue) {

        return getAttributeModWithDefault(getProperties(container), key, defaultValue);
    }

    private static CompoundTag getProperties(ItemStack container) {

        return container.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(TAG_PROPERTIES);
    }

    // endregion

    // region INTERNAL HELPERS
    private static void writeAugmentsToItem(ItemStack stack, ListTag list) {

        if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof EntityBlockCoFH block) {
            CompoundTag blockData = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
            blockData.put(TAG_AUGMENTS, list);
            BlockItem.setBlockEntityData(stack, block.getBlockEntityType(), blockData);
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_AUGMENTS));
        } else if (stack.has(DataComponents.BLOCK_ENTITY_DATA)) {
            CustomData.update(DataComponents.BLOCK_ENTITY_DATA, stack, tag -> tag.put(TAG_AUGMENTS, list));
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_AUGMENTS));
        } else {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(TAG_AUGMENTS, list));
        }
    }

    private static List<ItemStack> getAugments(ListTag list) {

        ArrayList<ItemStack> stacks = new ArrayList<>(list.size());
        var registries = StackData.builtInRegistries();
        for (int i = 0; i < list.size(); ++i) {
            stacks.add(StackData.readItem(registries, list.getCompound(i)));
        }
        return stacks.isEmpty() ? Collections.emptyList() : stacks;
    }

    private static ListTag getAugmentNBT(ItemStack stack) {

        CompoundTag blockData = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
        if (blockData.contains(TAG_AUGMENTS)) {
            return blockData.getList(TAG_AUGMENTS, TAG_COMPOUND);
        }
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getList(TAG_AUGMENTS, TAG_COMPOUND);
    }

    private static ListTag convertAugments(List<ItemStack> augments) {

        ListTag list = new ListTag();
        var registries = StackData.builtInRegistries();
        for (ItemStack augment : augments) {
            list.add(StackData.writeItem(registries, augment, new CompoundTag()));
        }
        return list;
    }
}
