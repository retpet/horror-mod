package ua.denys.props;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;

public class CounterRenderer extends TileEntitySpecialRenderer<PropTile> {
    @Override
    public void render(PropTile te, double x, double y, double z, float partial, int stage, float alpha) {
        if (te.item.isEmpty()) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.95, z + 0.5);
        Minecraft.getMinecraft().getRenderItem().renderItem(te.item, ItemCameraTransforms.TransformType.GROUND);
        GlStateManager.popMatrix();
    }
}
