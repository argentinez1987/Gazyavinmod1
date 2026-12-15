package com.example.footballmod;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class FootballerRenderer extends HumanoidMobRenderer<FootballerEntity, FootballerModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(FootballMod.MODID, "textures/entity/footballer.png");

    public FootballerRenderer(EntityRendererProvider.Context context) {
        super(context, new FootballerModel(context.bakeLayer(FootballerModel.LAYER)), 1.0F);
        this.addLayer(new FootballerEyesLayer(this));
    }

    @Override
    protected void scale(FootballerEntity entity, PoseStack poseStack, float partialTick) {
        // Модель 33 px в высоту и 22 px в ширину -> ~3 x 2 блока
        poseStack.scale(1.45F, 1.45F, 1.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(FootballerEntity entity) {
        return TEXTURE;
    }
}
