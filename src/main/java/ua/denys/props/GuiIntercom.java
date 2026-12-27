package ua.denys.props;

import net.minecraft.util.math.BlockPos;

public class GuiIntercom extends GuiImage {
    private static final int[] ROWS = {778, 855, 932, 1026};
    private static final int[] KEY_X = {122, 223, 323};
    private static final int[] KEY_Y = {392, 479, 565, 650};
    private static final String[] KEYS = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#"};
    private final BlockPos pos;
    private String number = "";

    GuiIntercom(BlockPos pos) {
        super("intercom", 864, 1152);
        this.pos = pos;
    }

    @Override
    void paint() {
        drawRect(116, 176, 424, 278, 0xFFA9D879);
        text(number.isEmpty() ? "НАБЕРІТЬ КВ." : "КВ. " + number, 140, 215, 3F, 0x203018);
        inventory(90, 77.4, ROWS, 66, -1);
    }

    @Override
    void click(int x, int y) {
        for (int i = 0; i < 12; i++) {
            int kx = KEY_X[i % 3], ky = KEY_Y[i / 3];
            if (!in(x, y, kx, ky, kx + 80, ky + 68)) continue;
            if (KEYS[i].equals("*")) number = "";
            else if (KEYS[i].equals("#")) send(number);
            else if (number.length() < 4) number += KEYS[i];
        }
        if (in(x, y, 460, 408, 590, 480)) number = "";
        if (in(x, y, 625, 408, 755, 480)) send(number);
        if (in(x, y, 460, 560, 610, 700) || in(x, y, 672, 626, 746, 698)) send("rfid");
    }

    private void send(String data) {
        HorrorProps.net.sendToServer(new Msg(Msg.INTERCOM, pos, data));
        mc.displayGuiScreen(null);
    }
}
