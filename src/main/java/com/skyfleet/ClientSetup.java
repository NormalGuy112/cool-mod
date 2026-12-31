package com.skyfleet;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SkyFleet.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(SkyFleet.AIRSHIP.get(), ShipRenderer::new);
    }

    static class ShipRenderer extends EntityRenderer<AirshipEntity> {
        private final BlockRenderDispatcher blocks;

        ShipRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            blocks = ctx.getBlockRenderDispatcher();
        }

        @Override
        public void render(AirshipEntity ship, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-yaw));
            for (int x = -1; x <= 1; x++) {
                for (int z = -2; z <= 2; z++) {
                    block(Blocks.SPRUCE_SLAB.defaultBlockState(), x, 0, z, pose, buf, light);
                    block(Blocks.WHITE_WOOL.defaultBlockState(), x, 3.5F, z, pose, buf, light);
                    if (x == 0) block(Blocks.WHITE_WOOL.defaultBlockState(), x, 4.5F, z, pose, buf, light);
                }
            }
            for (int x = -1; x <= 1; x += 2) {
                for (int z = -2; z <= 2; z += 4) {
                    for (int y = 0; y < 3; y++) block(Blocks.OAK_FENCE.defaultBlockState(), x, 0.5F + y, z, pose, buf, light);
                }
            }
            pose.popPose();
            super.render(ship, yaw, partial, pose, buf, light);
        }

        private void block(BlockState state, float x, float y, float z, PoseStack pose, MultiBufferSource buf, int light) {
            pose.pushPose();
            pose.translate(x - 0.5F, y, z - 0.5F);
            blocks.renderSingleBlock(state, pose, buf, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(AirshipEntity ship) { return InventoryMenu.BLOCK_ATLAS; }
    }
}
