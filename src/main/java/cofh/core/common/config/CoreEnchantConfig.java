package cofh.core.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.function.Supplier;

import static cofh.lib.util.Constants.TRUE;

public class CoreEnchantConfig implements IBaseConfig {

    @Override
    public void apply(ModConfigSpec.Builder builder) {

        builder.push("Enchantments");

        improvedFeatherFalling = builder
                .comment("If TRUE, Feather Falling will prevent Farmland from being trampled. This option will work with alternative versions (overrides) of Feather Falling.")
                .define("Improved Feather Falling", improvedFeatherFalling);

        improvedMending = builder
                .comment("If TRUE, Mending behavior is altered so that Experience Orbs always repair items if possible, and the most damaged item is prioritized. This option may not work with alternative versions (overrides) of Mending.")
                .define("Improved Mending", improvedMending);

        builder.push("Holding");
        enableHolding = builder
                .comment("Apply the Holding storage capacity bonus. Its maximum level and acquisition are defined by the enchantment datapack and tags.")
                .define("Enable", true);
        builder.pop();

        builder.pop();
    }

    @Override
    public void refresh() {

        holdingEnabled = enableHolding.get();
    }

    public static boolean improvedFeatherFalling() {

        return improvedFeatherFalling.get();
    }

    public static boolean improvedMending() {

        return improvedMending.get();
    }

    public static boolean holdingEnabled() {

        return holdingEnabled;
    }

    private static volatile boolean holdingEnabled = true;
    private static Supplier<Boolean> improvedFeatherFalling = TRUE;
    private static Supplier<Boolean> improvedMending = TRUE;

    private Supplier<Boolean> enableHolding;

}
