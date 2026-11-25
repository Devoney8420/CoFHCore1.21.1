package cofh.core.init;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public final class CoreDataComponents {

    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ID_COFH_CORE);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> CONTAINER_FLUID =
            COMPONENTS.registerComponentType("container_fluid",
                    builder -> builder.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    private CoreDataComponents() {
    }

    public static void register(IEventBus modEventBus) {

        COMPONENTS.register(modEventBus);
    }
}
