package github.kasuminova.novaeng.client.gui.jei;

import github.kasuminova.novaeng.novaeng_core.Tags;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.ITickTimer;
import mezz.jei.gui.TickTimer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nonnull;

public final class RainbowConfigButtonIcon implements IDrawable {
    private static final int SIZE = 16;
    private static final ResourceLocation[] FRAMES = createFrames();
    private final ITickTimer timer = new TickTimer(15, FRAMES.length - 1, false);

    private static ResourceLocation[] createFrames() {
        final ResourceLocation[] frames = new ResourceLocation[8];
        for (int index = 0; index < frames.length; index++) {
            frames[index] = new ResourceLocation(Tags.MOD_ID, "textures/gui/jei/config_button_cheat" + index + ".png");
        }
        return frames;
    }

    @Override
    public int getWidth() {
        return SIZE;
    }

    @Override
    public int getHeight() {
        return SIZE;
    }

    @Override
    public void draw(@Nonnull final Minecraft minecraft, final int xOffset, final int yOffset) {
        final int frame = timer.getValue();
        minecraft.getTextureManager().bindTexture(FRAMES[frame]);
        GlStateManager.pushMatrix();
        GlStateManager.translate(xOffset + SIZE / 2.0F, yOffset + SIZE / 2.0F, 0);
        GlStateManager.rotate(360.0F / FRAMES.length * frame, 0, 0, 1);
        Gui.drawModalRectWithCustomSizedTexture(-SIZE / 2, -SIZE / 2, 0, 0, SIZE, SIZE, SIZE, SIZE);
        GlStateManager.popMatrix();
    }
}
