package com.example.abandonedbamboovillage.client;

import com.example.abandonedbamboovillage.entity.BampythonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class BampythonModel extends EntityModel<BampythonEntity> {

    private final ModelPart head;
    private final ModelPart leafCrown;
    private final ModelPart neck;
    private final ModelPart[] body = new ModelPart[6];
    private final ModelPart tailA;
    private final ModelPart tailB;

    public BampythonModel(ModelPart root) {
        this.head      = root.getChild("head");
        this.leafCrown = head.getChild("leaf_crown");
        this.neck      = root.getChild("neck");
        for (int i = 0; i < 6; i++) body[i] = root.getChild("body" + i);
        this.tailA = root.getChild("tail_a");
        this.tailB = root.getChild("tail_b");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        // ── Kafa ────────────────────────────────────────────────────────────
        PartDefinition headPart = parts.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-5f, -6f, -10f, 10, 8, 10),
                PartPose.offset(0f, -20f, -16f));

        // ── Yaprak tacı (kafanın çocuğu) ─────────────────────────────────
        PartDefinition crown = headPart.addOrReplaceChild("leaf_crown",
                CubeListBuilder.create(), PartPose.offset(0f, -6f, -2f));
        crown.addOrReplaceChild("leaf_fl",
                CubeListBuilder.create().texOffs(32, 0).addBox(-8f, -10f, -2f, 8, 10, 2),
                PartPose.offsetAndRotation(-2f, 0f, 0f, 0f, 0f, -0.4f));
        crown.addOrReplaceChild("leaf_fr",
                CubeListBuilder.create().texOffs(32, 0).addBox(0f, -10f, -2f, 8, 10, 2),
                PartPose.offsetAndRotation(2f, 0f, 0f, 0f, 0f, 0.4f));
        crown.addOrReplaceChild("leaf_bl",
                CubeListBuilder.create().texOffs(32, 12).addBox(-7f, -8f, 0f, 7, 8, 2),
                PartPose.offsetAndRotation(-2f, 0f, 4f, 0f, 0.3f, -0.5f));
        crown.addOrReplaceChild("leaf_br",
                CubeListBuilder.create().texOffs(32, 12).addBox(0f, -8f, 0f, 7, 8, 2),
                PartPose.offsetAndRotation(2f, 0f, 4f, 0f, -0.3f, 0.5f));

        // ── Boyun ────────────────────────────────────────────────────────────
        parts.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(0, 18).addBox(-3.5f, -3.5f, -5f, 7, 7, 10),
                PartPose.offset(0f, -18f, -6f));

        // ── Gövde segmentleri (6 adet bambu eklemi) ──────────────────────
        int[] zOff = {6, 17, 28, 39, 50, 60};
        for (int i = 0; i < 6; i++) {
            parts.addOrReplaceChild("body" + i,
                    CubeListBuilder.create().texOffs(0, 24)
                            .addBox(-4.5f, -4.5f, -5.5f, 9, 9, 11),
                    PartPose.offset(0f, -16f, zOff[i]));
        }

        // ── Kuyruk ───────────────────────────────────────────────────────────
        parts.addOrReplaceChild("tail_a",
                CubeListBuilder.create().texOffs(0, 48).addBox(-3f, -3f, -4f, 6, 6, 9),
                PartPose.offset(0f, -16.5f, 71f));
        parts.addOrReplaceChild("tail_b",
                CubeListBuilder.create().texOffs(0, 57).addBox(-1.5f, -1.5f, 0f, 3, 3, 8),
                PartPose.offset(0f, -16.5f, 80f));

        return LayerDefinition.create(mesh, 128, 64);
    }

    // ── Animasyonlar ─────────────────────────────────────────────────────────
    @Override
    public void setupAnim(BampythonEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {

        switch (entity.getAnimState()) {
            case BampythonEntity.ANIM_IDLE    -> animIdle(ageInTicks);
            case BampythonEntity.ANIM_SLITHER -> animSlither(limbSwing, limbSwingAmount);
            case BampythonEntity.ANIM_STRIKE  -> animStrike(ageInTicks);
            case BampythonEntity.ANIM_COIL    -> animCoil(ageInTicks);
            case BampythonEntity.ANIM_RAGE    -> animRage(ageInTicks);
        }

        // Kafa her zaman oyuncuyu takip eder
        head.yRot = netHeadYaw  * (Mth.PI / 180f) * 0.5f;
        head.xRot = headPitch   * (Mth.PI / 180f) * 0.4f;

        // Yaprak tacı hafif sallanır
        leafCrown.zRot = Mth.sin(ageInTicks * 0.06f) * 0.12f;
    }

    /** IDLE: yavaş S-eğrisi sallantısı */
    private void animIdle(float t) {
        float s = Mth.sin(t * 0.04f);
        neck.yRot = s * 0.15f;
        for (int i = 0; i < 6; i++)
            body[i].yRot = Mth.sin(t * 0.04f + i * 0.5f) * 0.10f;
        tailA.yRot = Mth.sin(t * 0.04f + 3.0f) * 0.12f;
        tailB.yRot = Mth.sin(t * 0.04f + 3.5f) * 0.14f;
    }

    /** SLITHER: tam yılan dalgası */
    private void animSlither(float limbSwing, float swing) {
        float amp = swing * 0.8f;
        neck.yRot = Mth.cos(limbSwing * 0.5f) * amp;
        for (int i = 0; i < 6; i++) {
            float phase = limbSwing * 0.5f + (i + 1) * 0.45f;
            body[i].yRot = Mth.cos(phase) * amp;
            body[i].xRot = Mth.sin(phase * 0.5f) * 0.05f;
        }
        tailA.yRot = Mth.cos(limbSwing * 0.5f + 7 * 0.45f) * amp * 1.2f;
        tailB.yRot = Mth.cos(limbSwing * 0.5f + 8 * 0.45f) * amp * 1.4f;
    }

    /** STRIKE: kafa geri çekilir, sonra hızla ileri fırlar */
    private void animStrike(float t) {
        float wind = Mth.clamp(Mth.sin(t * 0.4f), -1f, 1f);
        head.xRot    = wind * 0.6f;
        neck.xRot    = wind * 0.3f;
        body[0].xRot = wind * 0.1f;
        if (t > 8f) {
            float lunge = Mth.clamp((t - 8f) / 6f, 0f, 1f);
            head.xRot    = -lunge * 0.9f;
            neck.xRot    = -lunge * 0.4f;
            body[0].xRot = -lunge * 0.15f;
        }
    }

    /** COIL: gövde kıvrılır, constrict için hazırlanır */
    private void animCoil(float t) {
        float coil = Mth.clamp(t / 20f, 0f, 1f);
        for (int i = 0; i < 6; i++)
            body[i].yRot = Mth.lerp(coil, body[i].yRot, (i % 2 == 0 ? 1f : -1f) * 0.5f);
        tailA.yRot = Mth.lerp(coil, tailA.yRot, -0.8f);
        tailB.yRot = Mth.lerp(coil, tailB.yRot,  1.0f);
    }

    /** RAGE: tüm vücut sarsılır, yapraklar açılır */
    private void animRage(float t) {
        float shake = Mth.sin(t * 1.5f) * 0.3f;
        neck.yRot = shake;
        for (int i = 0; i < 6; i++)
            body[i].yRot = shake * (i % 2 == 0 ? 1f : -1f);
        leafCrown.zRot = Mth.sin(t * 1.5f) * 0.5f;
        leafCrown.xRot = Mth.cos(t * 1.5f) * 0.2f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buf,
                               int light, int overlay, int color) {
        head.render(pose, buf, light, overlay, color);
        neck.render(pose, buf, light, overlay, color);
        for (ModelPart seg : body) seg.render(pose, buf, light, overlay, color);
        tailA.render(pose, buf, light, overlay, color);
        tailB.render(pose, buf, light, overlay, color);
    }
}
