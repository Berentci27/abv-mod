package com.example.abandonedbamboovillage.client;

import com.example.abandonedbamboovillage.AbandonedBambooVillageMod;
import com.example.abandonedbamboovillage.entity.BampythonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.LightTexture;

public class BampythonRenderer extends MobRenderer<BampythonEntity, BampythonModel> {

    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AbandonedBambooVillageMod.MODID, "textures/entity/bampython.png");
    public static final ResourceLocation TEXTURE_RAGE =
            ResourceLocation.fromNamespaceAndPath(AbandonedBambooVillageMod.MODID, "textures/entity/bampython_rage.png");
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(AbandonedBambooVillageMod.MODID, "bampython"), "main");

    public BampythonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BampythonModel(ctx.bakeLayer(LAYER_LOCATION)), 0.9f);
        addLayer(new RageGlowLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(BampythonEntity entity) {
        return TEXTURE;
    }

    // Warden boyutuna ölçekle
    @Override
    protected void scale(BampythonEntity entity, PoseStack pose, float partialTick) {
        pose.scale(1.15f, 1.15f, 1.15f);
    }

    // ── Rage parlaması katmanı ───────────────────────────────────────────────
    static class RageGlowLayer extends RenderLayer<BampythonEntity, BampythonModel> {

        RageGlowLayer(BampythonRenderer r) { super(r); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buf, int light,
                           BampythonEntity entity, float limbSwing, float limbSwingAmount,
                           float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {

            // Yalnızca %50 HP altında görünür
            if (entity.getHealth() >= entity.getMaxHealth() * 0.5f) return;

            float pulse = 0.3f + 0.2f * Mth.sin(ageInTicks * 0.2f);
            int color = net.minecraft.util.FastColor.ARGB32.color((int)(pulse * 255), 30, 220, 75);

            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE_RAGE));
            getParentModel().renderToBuffer(pose, vc, LightTexture.FULL_BRIGHT, light, color);
        }
    }
}
