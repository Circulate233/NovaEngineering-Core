package github.kasuminova.novaeng.client.renderer;

import codechicken.lib.render.state.GlStateTracker;
import com.brandon3055.brandonscore.utils.ModelUtils;
import com.brandon3055.draconicevolution.DEFeatures;
import com.brandon3055.draconicevolution.blocks.machines.EnergyStorageCore;
import com.brandon3055.draconicevolution.client.handler.ClientEventHandler;
import com.brandon3055.draconicevolution.client.render.shaders.DEShaders;
import com.brandon3055.draconicevolution.client.render.tile.RenderTileReactorCore;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.SpaceGeneratorControllerTile;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import org.jetbrains.annotations.NotNull;

public final class SpaceGeneratorRenderer extends TileEntitySpecialRenderer<SpaceGeneratorControllerTile> {
    // DE's diameter at 80,000 fuel and 9,000 degrees.
    private static final double DIAMETER = 2 * Math.cbrt(80_000D / 1296 * 10 / Math.PI);

    @Override
    public void render(@NotNull SpaceGeneratorControllerTile tile, double x, double y, double z,
                       float partialTicks, int destroyStage, float alpha) {
        if (destroyStage >= 0 || !tile.formed()) return;
        var snapshot = tile.dataSnapshot();
        if (snapshot == null || snapshot.machine() == null) return;
        byte mode = snapshot.machine().data().getByte("SpaceCore");
        if (mode != 1 && mode != 2) return;

        boolean shell = MinecraftForgeClient.getRenderPass() == 1;
        float ticks = ClientEventHandler.elapsedTicks + partialTicks;
        float lightX = OpenGlHelper.lastBrightnessX;
        float lightY = OpenGlHelper.lastBrightnessY;
        GlStateManager.pushMatrix();
        GlStateTracker.pushState();
        try {
            GlStateManager.translate(x, y + SpaceGeneratorControllerTile.CORE_HEIGHT, z);
            GlStateManager.disableLighting();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 200, 200);
            if (mode == 1) {
                storage(ticks, shell);
            } else if (shell) {
                RenderTileReactorCore.renderShield(0, 0, 0, partialTicks, 0.05F, ticks / 20, DIAMETER, DEShaders.useShaders());
            } else {
                RenderTileReactorCore.renderCore(0, 0, 0, partialTicks, 1.15F, ticks / 20, DIAMETER, DEShaders.useShaders());
            }
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
            GlStateTracker.popState();
            GlStateManager.popMatrix();
        }
    }

    private void storage(float ticks, boolean shell) {
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.translate(0.5, 0.5, 0.5);
        GlStateManager.scale(10.2, 10.2, 10.2);
        GlStateManager.rotate(ticks * (shell ? -0.25F : 0.5F), 0, 1, 0.5F);
        GlStateManager.translate(-0.5, -0.5, -0.5);
        var state = DEFeatures.energyStorageCore.getDefaultState().withProperty(EnergyStorageCore.RENDER_TYPE, shell ? 2 : 1);
        if (shell) {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            ModelUtils.renderQuadsRGB(ModelUtils.getModelQuads(state), 0.95F, 0.45F, 0);
        } else {
            GlStateManager.disableBlend();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 80 + (float) Math.abs(Math.sin(ticks / 100) * 100), 0);
            ModelUtils.renderQuadsRGB(ModelUtils.getModelQuads(state), 1, 0.28F, 0.05F);
        }
    }
}
