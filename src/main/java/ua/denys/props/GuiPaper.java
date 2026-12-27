package ua.denys.props;

import java.io.IOException;
import net.minecraft.util.math.BlockPos;

public class GuiPaper extends GuiImage {
    private static final int LINES = 25; // заголовок + 3 сторінки по 8 рядків
    private final BlockPos pos;
    private final boolean edit;
    private final String[] lines = new String[LINES];
    private int page, active = 0;

    GuiPaper(BlockPos pos, String data) {
        super("paper", 1344, 756);
        this.pos = pos;
        this.edit = data.charAt(0) == '1';
        String[] parts = data.substring(1).split("\\|", -1);
        for (int i = 0; i < LINES; i++) lines[i] = i < parts.length ? parts[i] : "";
    }

    @Override
    void paint() {
        drawRect(130, 200, 640, 254, 0xFFEFE3C6);
        drawRect(225, 484, 560, 502, 0xFFEFE3C6);
        drawRect(128, 505, 645, 684, 0xFFEFE3C6);
        line(0, 150, 212, 3.2F);
        for (int i = 0; i < 8; i++) {
            int x = i < 4 ? 135 : 395, y = 520 + (i % 4) * 40;
            line(1 + page * 8 + i, x, y, 1.4F);
        }
        text("аркуш " + (page + 1) + "/3", 1010, 650, 1.8F, 0x302418);
        if (edit) {
            drawRect(820, 690, 1010, 725, 0xFF3A5A30);
            text("ЗБЕРЕГТИ", 865, 700, 2F, 0xFFFFFF);
        }
    }

    private void line(int i, int x, int y, float size) {
        String cursor = edit && i == active ? "_" : "";
        text(lines[i] + cursor, x, y, size, 0x201810);
    }

    @Override
    void click(int x, int y) {
        if (in(x, y, 1215, 45, 1255, 80)) mc.displayGuiScreen(null);
        if (in(x, y, 1125, 635, 1170, 675) && page > 0) page--;
        if (in(x, y, 1172, 635, 1218, 675) && page < 2) page++;
        if (!edit) return;
        if (in(x, y, 130, 200, 640, 254)) active = 0;
        if (in(x, y, 128, 505, 645, 684)) {
            int row = Math.min(3, Math.max(0, (y - 510) / 40));
            active = 1 + page * 8 + (x < 390 ? 0 : 4) + row;
        }
        if (in(x, y, 820, 690, 1010, 725)) {
            HorrorProps.net.sendToServer(new Msg(Msg.SAVE_PAPER, pos, String.join("|", lines)));
            mc.displayGuiScreen(null);
        }
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        super.keyTyped(c, code);
        if (!edit) return;
        String s = lines[active];
        int max = active == 0 ? 24 : 26;
        if (code == 14 && !s.isEmpty()) lines[active] = s.substring(0, s.length() - 1);
        else if (code == 28 && active < LINES - 1) active++;
        else if (c >= ' ' && c != '|' && c != 127 && s.length() < max) lines[active] = s + c;
    }
}
