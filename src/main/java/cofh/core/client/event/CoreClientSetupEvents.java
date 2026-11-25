package cofh.core.client.event;

import cofh.core.client.PostEffect;
import cofh.core.client.gui.FluidFilterScreen;
import cofh.core.client.gui.ItemFilterScreen;
import cofh.core.client.model.FluidContainerItemModel;
import cofh.core.client.particle.impl.*;
import cofh.core.client.renderer.entity.ElectricFieldRenderer;
import cofh.core.client.renderer.entity.KnifeRenderer;
import cofh.core.client.renderer.entity.model.ArmorFullSuitModel;
import cofh.core.util.ProxyClient;
import cofh.lib.api.item.IColorableItem;
import cofh.lib.client.renderer.entity.NothingRenderer;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterGeometryLoaders;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

import java.util.ArrayList;
import java.util.List;

import static cofh.core.client.CoreKeys.MULTIMODE_DECREMENT;
import static cofh.core.client.CoreKeys.MULTIMODE_INCREMENT;
import static cofh.core.client.renderer.entity.model.ArmorFullSuitModel.ARMOR_FULL_SUIT_LAYER;
import static cofh.core.init.CoreEntities.ELECTRIC_FIELD;
import static cofh.core.init.CoreEntities.FROST_FIELD;
import static cofh.core.init.CoreEntities.THROWN_KNIFE;
import static cofh.core.init.CoreMenus.FLUID_FILTER_CONTAINER;
import static cofh.core.init.CoreMenus.ITEM_FILTER_CONTAINER;
import static cofh.core.init.CoreParticles.*;
import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

@EventBusSubscriber (value = Dist.CLIENT, modid = ID_COFH_CORE, bus = EventBusSubscriber.Bus.MOD)
public class CoreClientSetupEvents {

    private static final List<Item> COLORABLE_ITEMS = new ArrayList<>();

    private CoreClientSetupEvents() {

    }

    @SubscribeEvent
    public static void registerEntityLayers(final EntityRenderersEvent.RegisterLayerDefinitions event) {

        event.registerLayerDefinition(ARMOR_FULL_SUIT_LAYER, ArmorFullSuitModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(final EntityRenderersEvent.RegisterRenderers event) {

        event.registerEntityRenderer(THROWN_KNIFE.get(), KnifeRenderer::new);
        event.registerEntityRenderer(ELECTRIC_FIELD.get(), ElectricFieldRenderer::new);
        event.registerEntityRenderer(FROST_FIELD.get(), NothingRenderer::new);
    }

    @SubscribeEvent
    public static void registerMenuScreens(final RegisterMenuScreensEvent event) {

        event.register(FLUID_FILTER_CONTAINER.get(), FluidFilterScreen::new);
        event.register(ITEM_FILTER_CONTAINER.get(), ItemFilterScreen::new);
    }

    @SubscribeEvent
    public static void clientSetup(final FMLClientSetupEvent event) {

        event.enqueueWork(ProxyClient::registerItemModelProperties);
        event.enqueueWork(() -> CoreClientEvents.addNamespace(ID_COFH_CORE));
    }

    @SubscribeEvent
    public static void registerKeyMappings(final RegisterKeyMappingsEvent event) {

        event.register(MULTIMODE_INCREMENT);
        event.register(MULTIMODE_DECREMENT);
    }

    @SubscribeEvent
    public static void colorSetupItem(final RegisterColorHandlersEvent.Item event) {

        ItemColors colors = event.getItemColors();
        for (Item colorable : COLORABLE_ITEMS) {
            colors.register(((IColorableItem) colorable)::getColor, colorable);
        }
    }

    @SubscribeEvent
    public static void registerModels(final RegisterGeometryLoaders event) {

        event.register(ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, "fluid_container"), new FluidContainerItemModel.Loader());
    }

    @SubscribeEvent
    public static void registerParticleFactories(final RegisterParticleProvidersEvent event) {

        event.registerSpriteSet(FROST.get(), FrostParticle::factory);
        event.registerSpriteSet(PLASMA.get(), PlasmaBallParticle::factory);
        event.registerSpriteSet(SPARK.get(), SparkParticle::factory);

        event.registerSpriteSet(FIRE.get(), FireParticle::factory);
        event.registerSpriteSet(BLAST.get(), BlastParticle::factory);
        event.registerSpriteSet(MIST.get(), MistParticle::factory);

        event.registerSpriteSet(SHOCKWAVE.get(), ShockwaveParticle::factory);
        event.registerSpriteSet(BLAST_WAVE.get(), BlastWaveParticle::factory);
        event.registerSpriteSet(WIND_VORTEX.get(), WindVortexParticle::factory);
        event.registerSpriteSet(WIND_SPIRAL.get(), WindSpiralParticle::factory);

        event.registerSpriteSet(BEAM.get(), BeamParticle::factory);
        event.registerSpriteSet(STRAIGHT_ARC.get(), ArcParticle::factory);
        event.registerSpriteSet(SHARD.get(), ShardParticle::factory);
        event.registerSpriteSet(STREAM.get(), StreamParticle::factory);
    }

    @SubscribeEvent
    public static void registerReloadListeners(final RegisterClientReloadListenersEvent event) {

        for (PostEffect effect : PostEffect.getAllEffects()) {
            event.registerReloadListener(effect);
        }
    }

    // region HELPERS
    public static void addColorable(Item colorable) {

        if (colorable instanceof IColorableItem) {
            COLORABLE_ITEMS.add(colorable);
        }
    }
    // endregion
}
