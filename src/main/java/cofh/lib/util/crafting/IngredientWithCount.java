package cofh.lib.util.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.stream.Stream;

import static cofh.core.init.CoreRecipeSerializers.INGREDIENT_WITH_COUNT;

public record IngredientWithCount(Ingredient ingredient, int count) implements ICustomIngredient {

    public static final MapCodec<IngredientWithCount> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(IngredientWithCount::ingredient),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("count").forGetter(IngredientWithCount::count)
    ).apply(builder, IngredientWithCount::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, IngredientWithCount> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, IngredientWithCount::ingredient,
            ByteBufCodecs.VAR_INT, IngredientWithCount::count,
            IngredientWithCount::new
    );

    public IngredientWithCount {

        if (count < 1) {
            throw new IllegalArgumentException("Ingredient count must be positive");
        }
    }

    @Override
    public Stream<ItemStack> getItems() {

        return Arrays.stream(ingredient.getItems()).map(stack -> stack.copyWithCount(count));
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {

        return stack != null && stack.getCount() >= count && ingredient.test(stack);
    }

    @Override
    public boolean isSimple() {

        return false;
    }

    @Override
    public IngredientType<?> getType() {

        return INGREDIENT_WITH_COUNT.get();
    }
}
