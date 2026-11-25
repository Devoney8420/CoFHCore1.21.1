package cofh.core.util.helpers;

import cofh.core.common.item.ILeftClickHandlerItem;
import cofh.core.common.item.IMultiModeItem;
import com.google.common.base.Strings;
import com.google.common.collect.Sets;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;

import java.util.Objects;

import java.util.function.Predicate;

public final class ItemHelper {

    private ItemHelper() {

    }

    public static ItemStack consumeItem(ItemStack stack, int amount) {

        if (amount <= 0) {
            return stack;
        }
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Item item = stack.getItem();
        boolean largerStack = stack.getItem().getMaxStackSize(stack) > 1;
        // vanilla only alters the stack passed to hasContainerItem/etc. when the size is > 1

        if (largerStack) {
            stack.shrink(amount);
            if (stack.isEmpty()) {
                stack = ItemStack.EMPTY;
            }
        } else if (item.hasCraftingRemainingItem(stack)) {
            ItemStack ret = item.getCraftingRemainingItem(stack);
            if (ret.isEmpty()) {
                return ItemStack.EMPTY;
            }
            if (ret.isDamageableItem() && ret.getDamageValue() > ret.getMaxDamage()) {
                ret = ItemStack.EMPTY;
            }
            return ret;
        }
        return largerStack ? stack : ItemStack.EMPTY;
    }

    // region CLONESTACK
    public static ItemStack cloneStack(Item item) {

        return cloneStack(item, 1);
    }

    public static ItemStack cloneStack(Block block) {

        return cloneStack(block, 1);
    }

    public static ItemStack cloneStack(Item item, int stackSize) {

        if (item == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, stackSize);
    }

    public static ItemStack cloneStack(Block block, int stackSize) {

        if (block == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(block, stackSize);
    }

    public static ItemStack cloneStack(ItemStack stack, int stackSize) {

        if (stack.isEmpty() || stackSize <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack retStack = stack.copy();
        retStack.setCount(stackSize);

        return retStack;
    }

    public static ItemStack cloneStack(ItemStack stack) {

        return stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
    }
    // endregion

    // region NBT TAGS
    public static ItemStack copyTag(ItemStack container, ItemStack other) {

        if (!other.isEmpty()) {
            container.applyComponents(other.getComponentsPatch());
        }
        return container;
    }

    public static CompoundTag setItemStackTagName(CompoundTag tag, String name) {

        if (Strings.isNullOrEmpty(name)) {
            return null;
        }
        if (tag == null) {
            tag = new CompoundTag();
        }
        if (!tag.contains("display")) {
            tag.put("display", new CompoundTag());
        }
        tag.getCompound("display").putString("Name", name);
        return tag;
    }
    // endregion

    // region COMPARISON
    public static boolean itemsEqualWithTags(ItemStack stackA, ItemStack stackB) {

        return ItemStack.isSameItemSameComponents(stackA, stackB);
    }

    public static boolean itemsEqual(ItemStack stackA, ItemStack stackB) {

        return ItemStack.isSameItem(stackA, stackB);
    }

    public static boolean areItemStacksEqualIgnoreTags(ItemStack first, ItemStack second, String... fields) {

        return matchesIgnoringData(first, second, null, fields);
    }

    /** Compares stack identity, count and components while ignoring the selected storage data. */
    public static boolean matchesIgnoringData(ItemStack first, ItemStack second, DataComponentType<?> ignoredComponent, String... fields) {

        if (first.isEmpty() || second.isEmpty()) {
            return first.isEmpty() && second.isEmpty();
        }
        if (!ItemStack.isSameItem(first, second) || first.getCount() != second.getCount()) {
            return false;
        }
        var firstComponents = first.getComponents();
        var secondComponents = second.getComponents();
        for (DataComponentType<?> type : Sets.union(firstComponents.keySet(), secondComponents.keySet())) {
            if (type != DataComponents.CUSTOM_DATA && type != ignoredComponent
                    && !Objects.equals(firstComponents.get(type), secondComponents.get(type))) {
                return false;
            }
        }
        CompoundTag firstData = first.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        CompoundTag secondData = second.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        for (String field : fields) {
            firstData.remove(field);
            secondData.remove(field);
        }
        return firstData.equals(secondData);
    }
    // endregion

    // region HELD ITEMS
    public static boolean isPlayerHoldingSomething(Player player) {

        return !getHeldStack(player).isEmpty();
    }

    public static ItemStack getMainhandStack(Player player) {

        return player.getMainHandItem();
    }

    public static ItemStack getOffhandStack(Player player) {

        return player.getOffhandItem();
    }

    public static ItemStack getHeldStack(Player player) {

        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) {
            stack = player.getOffhandItem();
        }
        return stack;
    }

    public static InteractionHand getMatchingHand(Player player, Predicate<ItemStack> filter) {

        ItemStack stack = player.getMainHandItem();
        if (!stack.isEmpty() && filter.test(stack)) {
            return InteractionHand.MAIN_HAND;
        }
        stack = player.getOffhandItem();
        if (!stack.isEmpty() && filter.test(stack)) {
            return InteractionHand.OFF_HAND;
        }
        return InteractionHand.MAIN_HAND;
    }

    public static ItemStack getMatchingHeldStack(Player player, Predicate<ItemStack> filter) {

        ItemStack stack = player.getMainHandItem();
        if (!stack.isEmpty() && filter.test(stack)) {
            return stack;
        }
        stack = player.getOffhandItem();
        if (!stack.isEmpty() && filter.test(stack)) {
            return stack;
        }
        return ItemStack.EMPTY;
    }
    // endregion

    // region MODE CHANGE
    public static ItemStack getHeldMultiModeStack(Player player) {

        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || !(stack.getItem() instanceof IMultiModeItem)) {
            stack = player.getOffhandItem();
        }
        return stack;
    }

    public static boolean isPlayerHoldingMultiModeItem(Player player) {

        if (!isPlayerHoldingSomething(player)) {
            return false;
        }
        ItemStack heldItem = player.getMainHandItem();
        if (heldItem.getItem() instanceof IMultiModeItem) {
            return true;
        } else {
            heldItem = player.getOffhandItem();
            return heldItem.getItem() instanceof IMultiModeItem;
        }
    }

    public static boolean incrHeldMultiModeItemState(Player player) {

        if (!isPlayerHoldingSomething(player)) {
            return false;
        }
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        return mainHand.getItem() instanceof IMultiModeItem
                ? ((IMultiModeItem) mainHand.getItem()).incrMode(mainHand)
                : offHand.getItem() instanceof IMultiModeItem && ((IMultiModeItem) offHand.getItem()).incrMode(offHand);
    }

    public static boolean decrHeldMultiModeItemState(Player player) {

        if (!isPlayerHoldingSomething(player)) {
            return false;
        }
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        return mainHand.getItem() instanceof IMultiModeItem
                ? ((IMultiModeItem) mainHand.getItem()).decrMode(mainHand)
                : offHand.getItem() instanceof IMultiModeItem && ((IMultiModeItem) offHand.getItem()).decrMode(offHand);
    }

    public static void onHeldMultiModeItemChange(Player player) {

        ItemStack heldItem = getHeldMultiModeStack(player);
        ((IMultiModeItem) heldItem.getItem()).onModeChange(player, heldItem);
    }
    // endregion

    // region LEFT CLICK
    public static boolean isPlayerHoldingLeftClickItem(Player player) {

        if (!isPlayerHoldingSomething(player)) {
            return false;
        }
        return player.getMainHandItem().getItem() instanceof ILeftClickHandlerItem;
    }

    public static void onHeldLeftClickItem(Player player) {

        ItemStack heldItem = player.getMainHandItem();
        ((ILeftClickHandlerItem) heldItem.getItem()).onLeftClick(player, heldItem);
    }
    // endregion
}
