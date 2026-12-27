package ua.denys.props;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.BlockPos;

public class GuiFuses extends GuiScreen {
    private final BlockPos pos;
    private final boolean[] on;

    GuiFuses(BlockPos pos, String data) {
        this.pos = pos;
        this.on = new boolean[] {data.charAt(0) == '1', data.charAt(1) == '1'};
    }

    @Override
    public void initGui() {
        buttonList.clear();
        for (int i = 0; i < 2; i++) {
            buttonList.add(new GuiButton(i, width / 2 - 90 + i * 95, height / 2 - 10, 85, 20,
                    "№" + (i + 1) + (on[i] ? ": УВІМК" : ": ВИМК")));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        on[button.id] = !on[button.id];
        HorrorProps.net.sendToServer(new Msg(Msg.FUSE, pos, "" + button.id));
        initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawRect(width / 2 - 105, height / 2 - 45, width / 2 + 105, height / 2 + 30, 0xFF55574F);
        drawCenteredString(fontRenderer, "ЩИТОК, кв. 13", width / 2, height / 2 - 34, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partial);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
