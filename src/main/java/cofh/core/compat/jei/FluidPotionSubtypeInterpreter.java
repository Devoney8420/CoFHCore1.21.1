package cofh.core.compat.jei;

import cofh.core.common.fluid.PotionFluid;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidPotionSubtypeInterpreter implements IIngredientSubtypeInterpreter<FluidStack> {

    public static final FluidPotionSubtypeInterpreter INSTANCE = new FluidPotionSubtypeInterpreter();

    private FluidPotionSubtypeInterpreter() {
    }

    @Override
    public String apply(FluidStack ingredient, UidContext context) {

        if (!ingredient.has(DataComponents.POTION_CONTENTS)) {
            return IIngredientSubtypeInterpreter.NONE;
        }
        var contents = PotionFluid.potionContents(ingredient);
        StringBuilder identifier = new StringBuilder(contents.potion().flatMap(Holder::unwrapKey)
                .map(key -> key.location().toString()).orElse(""));
        for (MobEffectInstance effect : contents.getAllEffects()) {
            identifier.append(';').append(effect);
        }
        return identifier.toString();
    }
}
