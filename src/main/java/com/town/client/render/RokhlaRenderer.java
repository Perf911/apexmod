package com.town.client.render;

import com.town.entity.RokhlaEntity;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class RokhlaRenderer extends EntityRenderer<RokhlaEntity> {
    public RokhlaRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(RokhlaEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        matrices.scale(0.8f, 0.4f, 1.2f);
        BlockRenderManager brm = MinecraftClient.getInstance().getBlockRenderManager();
        brm.renderBlockAsEntity(Blocks.RED_CONCRETE.getDefaultState(), matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);
        if (entity.hasPallet) {
            matrices.translate(0, 1.0f, 0);
            brm.renderBlockAsEntity(Blocks.OAK_PLANKS.getDefaultState(), matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);
        }
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(RokhlaEntity entity) {
        return Identifier.ofVanilla("textures/block/red_concrete.png");
    }
}