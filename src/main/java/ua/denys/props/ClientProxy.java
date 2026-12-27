package ua.denys.props;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public class ClientProxy extends CommonProxy {
    @Override
    public void init() {
        ClientRegistry.bindTileEntitySpecialRenderer(PropTile.class, new CounterRenderer());
    }

    @Override
    public void open(int gui, BlockPos pos, String data) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            GuiScreen screen;
            if (gui == Msg.FUSES) screen = new GuiFuses(pos, data);
            else if (gui == Msg.WIRES) screen = new GuiWires(pos);
            else if (gui == Msg.INTERCOM) screen = new GuiIntercom(pos);
            else if (gui == Msg.PAPER) screen = new GuiPaper(pos, data);
            else screen = new GuiPad(pos, gui, data);
            Minecraft.getMinecraft().displayGuiScreen(screen);
        });
    }
}
