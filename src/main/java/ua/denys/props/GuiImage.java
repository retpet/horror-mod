package ua.denys.props;

import java.io.IOException;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Меню-картинка: усі координати в пікселях оригінальної картинки. */
public abstract class GuiImage extends GuiScreen {
    private final int w, h;
    private final ResourceLocation background;
    private float scale, left, top;

    GuiImage(String name, int w, int h) {
        this.w = w;
        this.h = h;
        this.background = tex(name);
    }

    static ResourceLocation tex(String name) {
        return new ResourceLocation(HorrorProps.ID, "textures/gui/" + name + ".png");
    }

    abstract void paint();
    abstract void click(int x, int y);

    static boolean in(int x, int y, int x1, int y1, int x2, int y2) {
        return x >= x1 && x < x2 && y >= y1 && y < y2;
    }

    void image(ResourceLocation r, int x, int y, int iw, int ih) {
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        mc.getTextureManager().bindTexture(r);
        drawModalRectWithCustomSizedTexture(x, y, 0, 0, iw, ih, iw, ih);
    }

    void text(String s, int x, int y, float size, int color) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(size, size, 1);
        fontRenderer.drawString(s, 0, 0, color);
        GlStateManager.popMatrix();
    }

    /** Справжній інвентар гравця поверх намальованих клітинок. */
    void inventory(int x0, double step, int[] rows, int cell, int selected) {
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 9; c++) {
                int slot = r == 3 ? c : 9 + r * 9 + c;
                int x = (int) (x0 + c * step), y = rows[r];
                if (slot == selected) drawRect(x, y, x + cell, y + cell, 0x8855FF55);
                ItemStack stack = mc.player.inventory.getStackInSlot(slot);
                if (stack.isEmpty()) continue;
                GlStateManager.pushMatrix();
                GlStateManager.translate(x + 4, y + 4, 0);
                GlStateManager.scale((cell - 8) / 16.0F, (cell - 8) / 16.0F, 1);
                RenderHelper.enableGUIStandardItemLighting();
                itemRender.renderItemAndEffectIntoGUI(stack, 0, 0);
                itemRender.renderItemOverlays(fontRenderer, stack, 0, 0);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.popMatrix();
            }
        }
    }

    static int slotAt(int x, int y, int x0, double step, int[] rows, int cell) {
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 9; c++) {
                int sx = (int) (x0 + c * step);
                if (in(x, y, sx, rows[r], sx + cell, rows[r] + cell)) return r == 3 ? c : 9 + r * 9 + c;
            }
        }
        return -1;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        scale = Math.min((width - 8) / (float) w, (height - 8) / (float) h);
        left = (width - w * scale) / 2;
        top = (height - h * scale) / 2;
        GlStateManager.pushMatrix();
        GlStateManager.translate(left, top, 0);
        GlStateManager.scale(scale, scale, 1);
        image(background, 0, 0, w, h);
        paint();
        GlStateManager.popMatrix();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button == 0 && scale > 0) click((int) ((mouseX - left) / scale), (int) ((mouseY - top) / scale));
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
