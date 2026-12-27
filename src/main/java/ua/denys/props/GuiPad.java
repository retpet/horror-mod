package ua.denys.props;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.BlockPos;

public class GuiPad extends GuiScreen {
    private final BlockPos pos;
    private final int type;
    private final String mode;
    private String entered = "";

    GuiPad(BlockPos pos, int type, String mode) { this.pos = pos; this.type = type; this.mode = mode; }

    @Override
    public void initGui() {
        buttonList.clear();
        int x = width / 2 - 40, y = height / 2 - 50;
        for (int i = 1; i <= 9; i++) {
            buttonList.add(new GuiButton(i, x + (i - 1) % 3 * 28, y + (i - 1) / 3 * 24, 24, 20, "" + i));
        }
        buttonList.add(new GuiButton(10, x, y + 72, 24, 20, "C"));
        buttonList.add(new GuiButton(0, x + 28, y + 72, 24, 20, "0"));
        buttonList.add(new GuiButton(11, x + 56, y + 72, 24, 20, "OK"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 10) {
            entered = "";
        } else if (button.id == 11) {
            HorrorProps.net.sendToServer(new Msg(type, pos, entered));
            mc.displayGuiScreen(null);
        } else if (entered.length() < 8) {
            entered += button.id;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        String title = mode.equals("new") ? "Придумай пароль (змінити не можна!)"
                : type == Msg.INTERCOM ? "Набери номер квартири" : "Введи код";
        drawCenteredString(fontRenderer, title, width / 2, height / 2 - 84, 0xFFFFFF);
        drawCenteredString(fontRenderer, entered.isEmpty() ? "- - -" : entered, width / 2, height / 2 - 66, 0x55FF55);
        super.drawScreen(mouseX, mouseY, partial);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
