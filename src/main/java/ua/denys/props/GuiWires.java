package ua.denys.props;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.BlockPos;

public class GuiWires extends GuiScreen {
    private static final String[] NAMES = {"Червоний", "Синій", "Жовтий", "Зелений"};
    private static final int[] COLORS = {0xFFD03030, 0xFF3060D0, 0xFFE0C030, 0xFF30A040};
    private final BlockPos pos;
    private final List<Integer> right = new ArrayList<>();
    private final boolean[] done = new boolean[4];
    private int picked = -1;

    GuiWires(BlockPos pos) {
        this.pos = pos;
        for (int i = 0; i < 4; i++) right.add(i);
        Collections.shuffle(right);
    }

    @Override
    public void initGui() {
        buttonList.clear();
        for (int i = 0; i < 4; i++) {
            int y = height / 2 - 48 + i * 26;
            buttonList.add(new GuiButton(i, width / 2 - 110, y, 70, 20, NAMES[i]));
            buttonList.add(new GuiButton(4 + i, width / 2 + 40, y, 70, 20, NAMES[right.get(i)]));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id < 4) {
            picked = button.id;
        } else if (picked >= 0) {
            if (right.get(button.id - 4) == picked) done[picked] = true;
            else for (int i = 0; i < 4; i++) done[i] = false; // коротке замикання: спочатку
            picked = -1;
            if (done[0] && done[1] && done[2] && done[3]) {
                HorrorProps.net.sendToServer(new Msg(Msg.REPAIR, pos, ""));
                mc.displayGuiScreen(null);
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "З'єднай проводи. Помилка скидає все!", width / 2, height / 2 - 70, 0xFFFFFF);
        for (int i = 0; i < 4; i++) {
            int y = height / 2 - 40 + i * 26;
            drawRect(width / 2 - 38, y, width / 2 - 22, y + 4, COLORS[i]);
            int c = right.get(i);
            drawRect(width / 2 + 22, y, width / 2 + 38, y + 4, COLORS[c]);
            if (done[c]) drawRect(width / 2 - 22, y, width / 2 + 22, y + 4, COLORS[c]);
        }
        super.drawScreen(mouseX, mouseY, partial);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
