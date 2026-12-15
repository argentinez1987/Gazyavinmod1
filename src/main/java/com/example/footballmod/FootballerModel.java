package com.example.footballmod;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Толстая модель: широкое тело с животом, объёмные ноги,
 * стопы развёрнуты носками в стороны, плюс нос, уши и очки отдельными кубами.
 * Текстура 128x128 (см. tools/make_texture.py).
 */
public class FootballerModel extends HumanoidModel<FootballerEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(FootballMod.MODID, "footballer"), "main");

    private static final float FOOT_SPLAY = (float) (Math.PI / 4.0); // по 45° наружу: угол между стопами 90°

    private final ModelPart bellyArm;

    public FootballerModel(ModelPart root) {
        super(root);
        this.bellyArm = root.getChild("body").getChild("belly").getChild("belly_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Голова + детали лица
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -9F, -4.5F, 10, 9, 9), PartPose.ZERO);
        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(48, 0).addBox(-1F, -4F, -6.5F, 2, 2, 2), PartPose.ZERO);
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create().texOffs(40, 0).addBox(-6F, -5F, -1F, 1, 3, 2), PartPose.ZERO);
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create().texOffs(40, 0).mirror().addBox(5F, -5F, -1F, 1, 3, 2), PartPose.ZERO);
        head.addOrReplaceChild("glasses",
                CubeListBuilder.create().texOffs(60, 0).addBox(-5F, -6F, -5.5F, 10, 3, 1), PartPose.ZERO);

        // Слой волос (полубокс)
        root.addOrReplaceChild("hat",
                CubeListBuilder.create().texOffs(0, 20)
                        .addBox(-5F, -9F, -4.5F, 10, 9, 9, new CubeDeformation(0.4F)), PartPose.ZERO);

        // Толстое тело + живот
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 40).addBox(-6F, 0F, -4F, 12, 12, 8), PartPose.ZERO);
        PartDefinition belly = body.addOrReplaceChild("belly",
                CubeListBuilder.create().texOffs(44, 40).addBox(-5.5F, 4F, -8F, 11, 7, 4), PartPose.ZERO);
        // Рука, которая выезжает из центра живота (спрятана внутри, пока не стреляет)
        belly.addOrReplaceChild("belly_arm",
                CubeListBuilder.create().texOffs(96, 0).addBox(-1.5F, -1.5F, -10F, 3, 3, 10),
                PartPose.offset(0F, 7.5F, 2F));

        // Толстые руки
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(0, 64).addBox(-2.5F, -2F, -2.5F, 5, 12, 5),
                PartPose.offset(-8.5F, 2F, 0F));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(0, 64).mirror().addBox(-2.5F, -2F, -2.5F, 5, 12, 5),
                PartPose.offset(8.5F, 2F, 0F));

        // Толстые ноги + развёрнутые в стороны стопы
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(44, 64).addBox(-2.5F, 0F, -2.5F, 5, 10, 5),
                PartPose.offset(-3F, 12F, 0F));
        rightLeg.addOrReplaceChild("right_foot",
                CubeListBuilder.create().texOffs(70, 64).addBox(-2.5F, 0F, -4.5F, 5, 2, 7),
                PartPose.offsetAndRotation(0F, 10F, 0F, 0F, FOOT_SPLAY, 0F));

        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(44, 64).mirror().addBox(-2.5F, 0F, -2.5F, 5, 10, 5),
                PartPose.offset(3F, 12F, 0F));
        leftLeg.addOrReplaceChild("left_foot",
                CubeListBuilder.create().texOffs(70, 64).mirror().addBox(-2.5F, 0F, -4.5F, 5, 2, 7),
                PartPose.offsetAndRotation(0F, 10F, 0F, 0F, -FOOT_SPLAY, 0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(FootballerEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        // Переваливающаяся походка
        this.body.zRot = Mth.cos(limbSwing * 0.6662F) * 0.12F * limbSwingAmount;

        // Выезд руки из живота
        float p = entity.getArmProgress(ageInTicks - entity.tickCount);
        this.bellyArm.visible = p > 0.03F;
        this.bellyArm.z = 2.0F - 8.0F * p;
    }
}
