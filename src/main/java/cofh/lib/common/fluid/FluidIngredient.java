package cofh.lib.common.fluid;

import cofh.lib.util.helpers.StackData;
import com.google.common.collect.Lists;
import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class FluidIngredient implements Predicate<FluidStack> {

    public static final FluidIngredient EMPTY = new FluidIngredient(Stream.empty());
    private final IFluidList[] values;
    private FluidStack[] fluidStacks;
    private int amount;
    private CompoundTag tag;

    // public static final Codec<FluidIngredient> CODEC;

    protected FluidIngredient(Stream<? extends IFluidList> fluidLists) {

        this.values = fluidLists.toArray(IFluidList[]::new);
    }

    public FluidIngredient setAmount(int amount) {

        if (!isEmpty()) {
            this.amount = amount;
            fluidStacks = null;
        }
        return this;
    }

    public FluidIngredient setTag(CompoundTag tag) {

        if (!isEmpty()) {
            this.tag = tag.copy();
            fluidStacks = null;
        }
        return this;
    }

    public FluidStack[] getFluids() {

        this.dissolve();
        return this.fluidStacks;
    }

    private void dissolve() {

        if (this.fluidStacks == null) {
            this.fluidStacks = Arrays.stream(values)
                    .flatMap(ingredientList -> ingredientList.getFluids().stream())
                    .filter(stack -> !stack.isEmpty())
                    .distinct()
                    .map(stack -> amount > 0 ? stack.copyWithAmount(amount) : stack.copy())
                    .toArray(FluidStack[]::new);
            if (tag != null) {
                var registries = StackData.builtInRegistries();
                for (FluidStack stack : fluidStacks) {
                    StackData.applyLegacyFluidData(registries, stack, tag);
                }
            }
        }
    }

    @Override
    public boolean test(@Nullable FluidStack test) {

        if (test == null) {
            return false;
        } else {
            this.dissolve();
            if (this.fluidStacks.length == 0) {
                return test.isEmpty();
            } else {
                for (FluidStack fluidstack : this.fluidStacks) {
                    if (fluidstack.getFluid() == test.getFluid()) {
                        return true;
                    }
                }
                return false;
            }
        }
    }

    public final void toNetwork(RegistryFriendlyByteBuf buffer) {

        this.dissolve();
        buffer.writeVarInt(this.fluidStacks.length);
        buffer.writeVarInt(this.amount);
        for (FluidStack matchingStack : this.fluidStacks) {
            FluidStack.OPTIONAL_STREAM_CODEC.encode(buffer, matchingStack);
        }
    }

    public JsonElement toJson() {

        JsonElement entries;
        if (values.length == 1) {
            entries = values[0].serialize();
        } else {
            JsonArray array = new JsonArray();
            for (IFluidList list : values) {
                array.add(list.serialize());
            }
            entries = array;
        }

        if (amount <= 0 && tag == null) {
            return entries;
        }
        JsonObject json = new JsonObject();
        json.add("value", entries);
        if (amount > 0) {
            json.addProperty("amount", amount);
        }
        if (tag != null) {
            json.addProperty("nbt", tag.toString());
        }
        return json;
    }

    public boolean isEmpty() {

        return this.values.length == 0 && (this.fluidStacks == null || this.fluidStacks.length == 0);
    }

    public static FluidIngredient fromValues(Stream<? extends IFluidList> stream) {

        FluidIngredient fluidIngredient = new FluidIngredient(stream);
        return fluidIngredient.values.length == 0 ? EMPTY : fluidIngredient;
    }

    public static FluidIngredient of(FluidStack... stacks) {

        return of(Arrays.stream(stacks));
    }

    public static FluidIngredient of(Stream<FluidStack> stacks) {

        return fromValues(stacks.filter((stack) -> !stack.isEmpty()).map(SingleFluidList::new));
    }

    public static FluidIngredient of(TagKey<Fluid> tagIn, int amount) {

        return fromValues(Stream.of(new FluidIngredient.TagList(tagIn, amount)));
    }

    public static FluidIngredient fromNetwork(RegistryFriendlyByteBuf buffer) {

        int i = buffer.readVarInt();
        int amount = buffer.readVarInt();
        return fromValues(Stream.generate(() -> new SingleFluidList(FluidStack.OPTIONAL_STREAM_CODEC.decode(buffer))).limit(i)).setAmount(amount);
    }

    public static FluidIngredient fromJson(@Nullable JsonElement jsonElement) {

        if (jsonElement != null && !jsonElement.isJsonNull()) {
            if (jsonElement.isJsonObject()) {
                return fromValues(Stream.of(valueFromJson(jsonElement.getAsJsonObject())));
            } else if (jsonElement.isJsonArray()) {
                JsonArray jsonarray = jsonElement.getAsJsonArray();
                if (jsonarray.size() == 0) {
                    throw new JsonSyntaxException("Fluid array cannot be empty, at least one fluid must be defined");
                } else {
                    return fromValues(StreamSupport.stream(jsonarray.spliterator(), false).map((p_209355_0_) -> valueFromJson(GsonHelper.convertToJsonObject(p_209355_0_, "fluid"))));
                }
            } else {
                throw new JsonSyntaxException("Expected fluid to be object or array of objects");
            }
        } else {
            throw new JsonSyntaxException("Fluid cannot be null");
        }
    }

    public static FluidIngredient.IFluidList valueFromJson(JsonObject jsonObject) {

        if (jsonObject.has("fluid") && jsonObject.has("fluid_tag")) {
            throw new JsonParseException("A fluid ingredient entry is either a fluid tag or a fluid, not both");
        } else if (jsonObject.has("fluid")) {
            ResourceLocation resourcelocation1 = ResourceLocation.parse(GsonHelper.getAsString(jsonObject, "fluid"));
            Fluid fluid = BuiltInRegistries.FLUID.getOptional(resourcelocation1).orElse(null);
            if (fluid == null) {
                throw new JsonSyntaxException("Unknown fluid '" + resourcelocation1 + "'");
            }
            int amount = FluidType.BUCKET_VOLUME;
            if (jsonObject.has("amount")) {
                amount = jsonObject.get("amount").getAsInt();
            } else if (jsonObject.has("count")) {
                amount = jsonObject.get("count").getAsInt();
            }
            FluidStack stack = new FluidStack(fluid, amount);
            if (jsonObject.has("components")) {
                var ops = RegistryOps.create(JsonOps.INSTANCE, StackData.builtInRegistries());
                stack.applyComponents(DataComponentPatch.CODEC.parse(ops, jsonObject.get("components")).getOrThrow());
            }
            return new FluidIngredient.SingleFluidList(stack);
        } else if (jsonObject.has("fluid_tag")) {
            ResourceLocation resourcelocation = ResourceLocation.parse(GsonHelper.getAsString(jsonObject, "fluid_tag"));
            TagKey<Fluid> key = FluidTags.create(resourcelocation);
            int amount = FluidType.BUCKET_VOLUME;
            if (jsonObject.has("amount")) {
                amount = jsonObject.get("amount").getAsInt();
            } else if (jsonObject.has("count")) {
                amount = jsonObject.get("count").getAsInt();
            }
            return new FluidIngredient.TagList(key, amount);
        } else {
            throw new JsonParseException("A fluid ingredient entry needs either a fluid_tag or a fluid");
        }
    }

    public interface IFluidList {

        Collection<FluidStack> getFluids();

        JsonObject serialize();

    }

    public static class SingleFluidList implements FluidIngredient.IFluidList {

        private final FluidStack fluid;

        public SingleFluidList(FluidStack fluid) {

            this.fluid = fluid.copy();
        }

        public Collection<FluidStack> getFluids() {

            return Collections.singleton(this.fluid);
        }

        public JsonObject serialize() {

            JsonObject jsonobject = new JsonObject();
            jsonobject.addProperty("fluid", BuiltInRegistries.FLUID.getKey(this.fluid.getFluid()).toString());
            jsonobject.addProperty("amount", this.fluid.getAmount());
            if (!fluid.getComponentsPatch().isEmpty()) {
                var ops = RegistryOps.create(JsonOps.INSTANCE, StackData.builtInRegistries());
                jsonobject.add("components", DataComponentPatch.CODEC.encodeStart(ops, fluid.getComponentsPatch()).getOrThrow());
            }
            return jsonobject;
        }

    }

    public static class TagList implements FluidIngredient.IFluidList {

        private final TagKey<Fluid> tag;
        private final int amount;

        public TagList(TagKey<Fluid> tag, int amount) {

            this.tag = tag;
            this.amount = amount;
        }

        public Collection<FluidStack> getFluids() {

            List<FluidStack> list = Lists.newArrayList();

            for (Holder<Fluid> fluid : BuiltInRegistries.FLUID.getTagOrEmpty(this.tag)) {
                list.add(new FluidStack(fluid.value(), amount));
            }
            return list;
        }

        public JsonObject serialize() {

            JsonObject jsonobject = new JsonObject();
            jsonobject.addProperty("fluid_tag", tag.location().toString());
            jsonobject.addProperty("amount", this.amount);
            return jsonobject;
        }

    }

}
