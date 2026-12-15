package com.example.footballmod;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/** Красные светящиеся глаза, пока моб разозлён. */
public class FootballerEyesLayer extends EyesLayer<FootballerEntity, FootballerModel> {

    private static final RenderType EYES = RenderType.eyes(
            ResourceLocation.fromNamespaceAndPath(FootballMod.MODID, "textures/entity/footballer_eyes.png"));

    public FootballerEyesLayer(RenderLayerParent<FootballerEntity, FootballerModel> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return EYES;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, FootballerEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isAggressive()) {
            super.render(poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount,
                    partialTicks, ageInTicks, netHeadYaw, headPitch);
        }
    }
}
