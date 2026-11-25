package cofh.lib.common.loot;

import cofh.lib.api.block.entity.ITileCallback;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;
import static net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY;

public class TileNBTSync extends LootItemConditionalFunction {

    public static final MapCodec<TileNBTSync> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance)
            .and(Codec.STRING.listOf().optionalFieldOf("block_entity_fields", List.of()).forGetter(function -> function.fields))
            .apply(instance, TileNBTSync::new));

    private static LootItemFunctionType<TileNBTSync> instance;
    private final List<String> fields;

    public static void setup() {

        if (instance == null) {
            instance = Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "nbt_sync"), new LootItemFunctionType<>(CODEC));
        }
    }

    protected TileNBTSync(List<LootItemCondition> conditions, List<String> fields) {

        super(conditions);
        this.fields = fields;
    }

    @Override
    public LootItemFunctionType<TileNBTSync> getType() {

        return instance;
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {

        BlockEntity tile = context.getParamOrNull(BLOCK_ENTITY);
        if (fields.isEmpty()) {
            return applyToStack(stack, tile);
        }
        if (tile != null) {
            var source = tile.saveCustomOnly(context.getLevel().registryAccess());
            var target = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
            for (String field : fields) {
                var value = source.get(field);
                if (value != null) {
                    target.put(field, value.copy());
                }
            }
            if (!target.isEmpty()) {
                BlockItem.setBlockEntityData(stack, tile.getType(), target);
            }
        }
        return stack;
    }

    public static ItemStack applyToStack(ItemStack stack, BlockEntity tile) {

        if (tile instanceof ITileCallback) {
            return ((ITileCallback) tile).createItemStackTag(stack);
        }
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> builder() {

        return simpleBuilder(conditions -> new TileNBTSync(conditions, List.of()));
    }

    public static LootItemConditionalFunction.Builder<?> copyBlockEntityFields(String... names) {

        List<String> fields = List.of(names);
        return simpleBuilder(conditions -> new TileNBTSync(conditions, fields));
    }

}
