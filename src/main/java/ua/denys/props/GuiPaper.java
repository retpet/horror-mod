package ua.denys.props;

import java.io.IOException;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.BlockPos;

public class GuiPaper extends GuiScreen {
    private static final int LINES = 9;
    private final boolean edit;
    private final String[] text = new String[LINES];
    private final GuiTextField[] fields = new GuiTextField[LINES];
    private final BlockPos pos;

    GuiPaper(BlockPos pos, String data) {
        this.pos = pos;
        this.edit = data.charAt(0) == '1';
        String[] parts = data.substring(1).split("\\|", -1);
        for (int i = 0; i < LINES; i++) text[i] = i < parts.length ? parts[i] : "";
    }

    @Override
    public void initGui() {
        buttonList.clear();
        for (int i = 0; i < LINES; i++) {
            fields[i] = new GuiTextField(i, fontRenderer, width / 2 - 110, height / 2 - 90 + i * 18, 220, 14);
            fields[i].setMaxStringLength(36);
            fields[i].setText(text[i]);
        }
        if (edit) buttonList.add(new GuiButton(0, width / 2 - 50, height / 2 + 78, 100, 20, "Зберегти"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        HorrorProps.net.sendToServer(new Msg(Msg.SAVE_PAPER, pos, String.join("|", text)));
        mc.displayGuiScreen(null);
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        super.keyTyped(c, code);
        if (!edit) return;
        for (int i = 0; i < LINES; i++) {
            if (fields[i].textboxKeyTyped(c, code)) text[i] = fields[i].getText().replace("|", "");
        }
    }

    @Override
    protected void mouseClicked(int x, int y, int button) throws IOException {
        super.mouseClicked(x, y, button);
        if (edit) for (GuiTextField f : fields) f.mouseClicked(x, y, button);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawRect(width / 2 - 120, height / 2 - 102, width / 2 + 120, height / 2 + 74, 0xFFD8CDAE);
        for (int i = 0; i < LINES; i++) {
            if (edit) fields[i].drawTextBox();
            else fontRenderer.drawString(text[i], width / 2 - 108, height / 2 - 88 + i * 18, 0x2A2016);
        }
        super.drawScreen(mouseX, mouseY, partial);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
