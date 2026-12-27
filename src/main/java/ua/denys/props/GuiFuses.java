package ua.denys.props;

import net.minecraft.util.math.BlockPos;

public class GuiFuses extends GuiImage {
    private static final int[] ROWS = {801, 874, 947, 1035};
    private static final int[] SOCKET_X = {84, 264, 446};
    private final BlockPos pos;
    private final String data; // 3 запобіжники, вимикач, поломка, запас
    private int selected = -1;

    GuiFuses(BlockPos pos, String data) {
        super("meter", 864, 1152);
        this.pos = pos;
        this.data = data;
    }

    @Override
    void paint() {
        boolean on = data.charAt(3) == '1', broken = data.charAt(4) == '1';
        boolean power = on && !broken && data.startsWith("111");
        drawRect(432, 448, 628, 504, 0xFF2E3134);
        for (int i = 0; i < 3; i++) {
            int state = data.charAt(i) - '0';
            image(tex("socket" + state), SOCKET_X[i], 508, 156, 214);
        }
        if (data.charAt(2) == '2') text("ПЕРЕГОРІВ", 470, 470, 2.2F, 0xFF6050);
        else text("ФАЗА 3", 485, 470, 2.2F, 0xFFFFFF);
        drawRect(668, 608, 796, 630, on ? 0xFF2F7D32 : 0xFF8B2020);
        text(on ? "УВІМК" : "ВИМК", 700, 611, 2F, 0xFFFFFF);
        text("x" + data.substring(5), 712, 705, 3F, 0xFFFFFF);
        drawRect(440, 301, 476, 337, power ? 0xFF40E050 : 0xFF501010);
        if (broken) {
            drawRect(150, 180, 496, 340, 0xEE200808);
            text("ПРОВОДКУ ЗЛАМАНО", 165, 225, 2.6F, 0xFF5040);
            text("клацни тут: викрутка + дріт", 165, 275, 2F, 0xFFFFFF);
        }
        inventory(107, 73.4, ROWS, 62, selected);
    }

    @Override
    void click(int x, int y) {
        int slot = slotAt(x, y, 107, 73.4, ROWS, 62);
        if (slot >= 0) {
            selected = slot;
            return;
        }
        for (int i = 0; i < 3; i++) {
            if (in(x, y, SOCKET_X[i], 508, SOCKET_X[i] + 156, 722)) send("s" + i + ":" + selected);
        }
        if (in(x, y, 672, 462, 792, 606)) send("w");
        if (in(x, y, 696, 682, 768, 754)) send("p:" + selected);
        if (data.charAt(4) == '1' && in(x, y, 150, 180, 496, 340)) {
            if (mc.player.inventory.hasItemStack(new net.minecraft.item.ItemStack(Things.SCREWDRIVER))
                    && mc.player.inventory.hasItemStack(new net.minecraft.item.ItemStack(Things.WIRE))) {
                mc.displayGuiScreen(new GuiWires(pos));
            }
        }
    }

    private void send(String action) {
        HorrorProps.net.sendToServer(new Msg(Msg.FUSE, pos, action));
    }
}
