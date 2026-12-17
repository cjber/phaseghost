package dev.cjber.phaseghost.client;

import dev.cjber.phaseghost.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class PhaseGhostClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ScreenshotMode.init();
    EntityModelLayerRegistry.registerModelLayer(GhostModel.LAYER, GhostModel::createBodyLayer);
    EntityRendererRegistry.register(ModEntities.GHOST, GhostRenderer::new);
  }
}
