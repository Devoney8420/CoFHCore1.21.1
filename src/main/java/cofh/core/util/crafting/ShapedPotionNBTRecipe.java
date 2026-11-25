package cofh.core.util.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

import static cofh.core.init.CoreRecipeSerializers.SHAPED_POTION_RECIPE_SERIALIZER;

public class ShapedPotionNBTRecipe implements CraftingRecipe {

    private final ShapedRecipe wrappedRecipe;

    public ShapedPotionNBTRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result) {

        this(new ShapedRecipe(group, category, pattern, result));
    }

    private ShapedPotionNBTRecipe(ShapedRecipe wrappedRecipe) {

        this.wrappedRecipe = wrappedRecipe;
    }

    private static boolean hasPotionEffects(ItemStack stack) {

        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return stack.is(Items.POTION) && contents != null && contents.hasEffects();
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {

        return wrappedRecipe.matches(input, level) && input.items().stream().anyMatch(ShapedPotionNBTRecipe::hasPotionEffects);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {

        ItemStack result = wrappedRecipe.assemble(input, registries);
        for (ItemStack stack : input.items()) {
            if (hasPotionEffects(stack)) {
                result.applyComponents(stack.getComponentsPatch());
                result.set(DataComponents.POTION_CONTENTS, stack.get(DataComponents.POTION_CONTENTS));
                break;
            }
        }
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {

        return wrappedRecipe.canCraftInDimensions(width, height);
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {

        return wrappedRecipe.getResultItem(registries);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {

        return wrappedRecipe.getIngredients();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {

        return SHAPED_POTION_RECIPE_SERIALIZER.get();
    }

    public int getRecipeWidth() {

        return wrappedRecipe.getWidth();
    }

    public int getRecipeHeight() {

        return wrappedRecipe.getHeight();
    }

    @Override
    public CraftingBookCategory category() {

        return wrappedRecipe.category();
    }

    @Override
    public String getGroup() {

        return wrappedRecipe.getGroup();
    }

    @Override
    public boolean showNotification() {

        return wrappedRecipe.showNotification();
    }

    public static class Serializer implements RecipeSerializer<ShapedPotionNBTRecipe> {

        public static final MapCodec<ShapedPotionNBTRecipe> CODEC = RecipeSerializer.SHAPED_RECIPE.codec()
                .xmap(ShapedPotionNBTRecipe::new, recipe -> recipe.wrappedRecipe);
        public static final StreamCodec<RegistryFriendlyByteBuf, ShapedPotionNBTRecipe> STREAM_CODEC =
                RecipeSerializer.SHAPED_RECIPE.streamCodec().map(ShapedPotionNBTRecipe::new, recipe -> recipe.wrappedRecipe);

        @Override
        public MapCodec<ShapedPotionNBTRecipe> codec() {

            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ShapedPotionNBTRecipe> streamCodec() {

            return STREAM_CODEC;
        }
    }
}
