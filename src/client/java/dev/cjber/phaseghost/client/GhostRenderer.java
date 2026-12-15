package dev.cjber.phaseghost.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cjber.phaseghost.entity.PhaseGhost;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GhostRenderer extends MobRenderer<PhaseGhost, GhostModel> {
  private static final ResourceLocation TEXTURE =
      ResourceLocation.fromNamespaceAndPath("phaseghost", "textures/entity/ghost.png");

  public GhostRenderer(EntityRendererProvider.Context context) {
    super(context, new GhostModel(context.bakeLayer(GhostModel.LAYER)), 0.3F);
  }

  @Override
  public ResourceLocation getTextureLocation(PhaseGhost entity) {
    return TEXTURE;
  }

  @Override
  protected RenderType getRenderType(
      PhaseGhost entity, boolean bodyVisible, boolean translucent, boolean glowing) {
    if (!bodyVisible) {
      return glowing ? RenderType.outline(TEXTURE) : null;
    }
    return RenderType.entityTranslucent(TEXTURE);
  }

  @Override
  protected void scale(PhaseGhost entity, PoseStack poseStack, float partialTick) {
    poseStack.scale(0.65F, 0.65F, 0.65F);
  }
}
