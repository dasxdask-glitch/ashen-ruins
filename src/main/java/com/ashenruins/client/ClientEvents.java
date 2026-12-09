package com.ashenruins.client;
import com.ashenruins.AshenRuins;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
@EventBusSubscriber(modid=AshenRuins.ID, bus=EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent public static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {event.register(AshenRuins.FORGE_MENU.get(),MoltenForgeScreen::new);}
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) { event.registerLayerDefinition(SovereignModel.LAYER, SovereignModel::createLayer); event.registerLayerDefinition(AttendantRenderer.LAYER,AttendantRenderer::createLayer);event.registerLayerDefinition(ImperialTroopRenderer.LAYER,ImperialTroopRenderer::createLayer); }
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(AshenRuins.SOVEREIGN.get(), SovereignRenderer::new); event.registerEntityRenderer(AshenRuins.ATTENDANT.get(),AttendantRenderer::new);event.registerEntityRenderer(AshenRuins.IMPERIAL_GUARD.get(),ImperialTroopRenderer::new);event.registerEntityRenderer(AshenRuins.IMPERIAL_PYROMANCER.get(),ImperialTroopRenderer::new);event.registerEntityRenderer(AshenRuins.IMPERIAL_CLERIC.get(),ImperialTroopRenderer::new);event.registerEntityRenderer(AshenRuins.IMPERIAL_SENTINEL.get(),ImperialTroopRenderer::new);event.registerEntityRenderer(AshenRuins.IMPERIAL_EMBER_KNIGHT.get(),ImperialTroopRenderer::new); }
}
