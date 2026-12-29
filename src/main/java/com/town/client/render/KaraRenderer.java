package com.town.client.render;

import com.town.entity.KaraEntity;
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

public class KaraRenderer extends EntityRenderer<KaraEntity> {
    public KaraRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(KaraEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.translate(0, 0, 0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        matrices.scale(1.3f, 1.0f, 1.6f);

        BlockRenderManager brm = MinecraftClient.getInstance().getBlockRenderManager();
        brm.renderBlockAsEntity(Blocks.YELLOW_CONCRETE.getDefaultState(), matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);

        matrices.translate(0, 0, -0.6);
        brm.renderBlockAsEntity(Blocks.IRON_BLOCK.getDefaultState(), matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);

        matrices.push();
        matrices.translate(0, entity.forkHeight * 0.25f, -0.9);
        brm.renderBlockAsEntity(Blocks.BLACK_CONCRETE.getDefaultState(), matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(KaraEntity entity) {
        return Identifier.ofVanilla("textures/block/iron_block.png");
    }
}