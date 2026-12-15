package dev.cjber.phaseghost.client;

import dev.cjber.phaseghost.entity.PhaseGhost;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class GhostModel extends HierarchicalModel<PhaseGhost> {
  public static final ModelLayerLocation LAYER =
      new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("phaseghost", "ghost"), "main");

  private final ModelPart root;
  private final ModelPart head;
  private final ModelPart body;
  private final ModelPart leftArm;
  private final ModelPart rightArm;
  private final ModelPart tail;

  public GhostModel(ModelPart root) {
    this.root = root;
    this.head = root.getChild("head");
    this.body = root.getChild("body");
    this.leftArm = this.body.getChild("left_arm");
    this.rightArm = this.body.getChild("right_arm");
    this.tail = this.body.getChild("tail");
  }

  public static LayerDefinition createBodyLayer() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition root = mesh.getRoot();
    root.addOrReplaceChild(
        "head",
        CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
        PartPose.offset(0.0F, -1.0F, 0.0F));
    PartDefinition body =
        root.addOrReplaceChild(
            "body",
            CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F),
            PartPose.offset(0.0F, -1.0F, 0.0F));
    body.addOrReplaceChild(
        "left_arm",
        CubeListBuilder.create().texOffs(32, 16).addBox(0.0F, -1.0F, -1.0F, 3.0F, 7.0F, 2.0F),
        PartPose.offset(4.0F, 1.0F, 0.0F));
    body.addOrReplaceChild(
        "right_arm",
        CubeListBuilder.create().texOffs(44, 16).addBox(-3.0F, -1.0F, -1.0F, 3.0F, 7.0F, 2.0F),
        PartPose.offset(-4.0F, 1.0F, 0.0F));
    body.addOrReplaceChild(
        "tail",
        CubeListBuilder.create().texOffs(0, 40).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 8.0F, 4.0F),
        PartPose.offset(0.0F, 12.0F, 0.0F));
    return LayerDefinition.create(mesh, 64, 64);
  }

  @Override
  public ModelPart root() {
    return this.root;
  }

  @Override
  public void setupAnim(
      PhaseGhost entity,
      float limbSwing,
      float limbSwingAmount,
      float ageInTicks,
      float netHeadYaw,
      float headPitch) {
    this.root().getAllParts().forEach(ModelPart::resetPose);
    this.root.y = Mth.cos(ageInTicks * 0.1F) * 0.6F;
    this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
    this.head.xRot = headPitch * (float) (Math.PI / 180.0);
    float sway = Mth.sin(ageInTicks * 0.08F);
    this.body.zRot = sway * 0.06F;
    this.leftArm.zRot = 0.25F + sway * 0.18F;
    this.rightArm.zRot = -0.25F - sway * 0.18F;
    this.leftArm.xRot = Mth.sin(ageInTicks * 0.12F) * 0.15F;
    this.rightArm.xRot = Mth.cos(ageInTicks * 0.12F) * 0.15F;
    this.tail.xRot = Mth.sin(ageInTicks * 0.09F) * 0.2F;
    this.tail.yRot = Mth.cos(ageInTicks * 0.07F) * 0.15F;
  }
}
