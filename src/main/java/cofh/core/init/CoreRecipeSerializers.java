package cofh.core.init;

import cofh.core.util.crafting.SecureRecipe;
import cofh.core.util.crafting.ShapedPotionNBTRecipe;
import cofh.lib.common.conditions.FlagSetCondition;
import cofh.lib.common.conditions.TagExistsCondition;
import cofh.lib.util.crafting.IngredientWithCount;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import static cofh.core.CoFHCore.CONDITION_CODECS;
import static cofh.core.CoFHCore.RECIPE_SERIALIZERS;
import static cofh.core.util.references.CoreIDs.ID_CRAFTING_POTION;
import static cofh.core.util.references.CoreIDs.ID_CRAFTING_SECURABLE;
import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public class CoreRecipeSerializers {

    private CoreRecipeSerializers() {

    }

    private static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, ID_COFH_CORE);

    public static final DeferredHolder<IngredientType<?>, IngredientType<IngredientWithCount>> INGREDIENT_WITH_COUNT =
            INGREDIENT_TYPES.register("counted", () -> new IngredientType<>(IngredientWithCount.CODEC, IngredientWithCount.STREAM_CODEC));

    public static void register(IEventBus modEventBus) {

        INGREDIENT_TYPES.register(modEventBus);
    }

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<FlagSetCondition>> FLAG_SET_CONDITION = CONDITION_CODECS.register("flag_set", () -> FlagSetCondition.CODEC);
    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<TagExistsCondition>> TAG_EXISTS_CONDITION = CONDITION_CODECS.register("tag_exists", () -> TagExistsCondition.CODEC);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ShapedPotionNBTRecipe>> SHAPED_POTION_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register(ID_CRAFTING_POTION, ShapedPotionNBTRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SecureRecipe>> SECURE_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register(ID_CRAFTING_SECURABLE, () -> new SimpleCraftingRecipeSerializer<>(SecureRecipe::new));

}
