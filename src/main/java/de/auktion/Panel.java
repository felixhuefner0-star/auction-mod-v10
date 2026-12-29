package de.auktion;

import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Die dunkelrote Auktionsanzeige (im Spiel und im Menü). */
public final class Panel {
    public static final int WIDTH = 190;
    public static final int HEIGHT = 140;
    public static int BG, BORDER, BOX, GLOW, BUTTON, BUTTON_HOVER;

    /** Berechnet alle Farbtöne aus der gewählten Hauptfarbe. */
    public static void applyColor() {
        BORDER = 0xFF000000 | Config.color;
        GLOW = 0x66000000 | Config.color;
        BG = shade(0.2f, 0xE6);
        BOX = shade(0.1f, 0xFF);
        BUTTON = shade(0.6f, 0xFF);
        BUTTON_HOVER = shade(0.9f, 0xFF);
    }

    private static int shade(float f, int alpha) {
        int r = (int) (((Config.color >> 16) & 255) * f);
        int g = (int) (((Config.color >> 8) & 255) * f);
        int b = (int) ((Config.color & 255) * f);
        return alpha << 24 | r << 16 | g << 8 | b;
    }

    public static void frame(GuiGraphics g, int x, int y, int w, int h) {
        round(g, x, y, w, h, 8, BG, BORDER);
    }

    /** Rechteck mit runden Ecken und dünnem Rand. */
    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int fill, int border) {
        for (int row = 0; row < h; row++) {
            int d = Math.min(row, h - 1 - row);
            int in = inset(r, d);
            g.fill(x + in, y + row, x + w - in, y + row + 1, fill);
            if (d == 0) {
                g.fill(x + in, y + row, x + w - in, y + row + 1, border);
            } else {
                int edge = Math.max(1, inset(r, d - 1) - in);
                g.fill(x + in, y + row, x + in + edge, y + row + 1, border);
                g.fill(x + w - in - edge, y + row, x + w - in, y + row + 1, border);
            }
        }
    }

    private static int inset(int r, int d) {
        if (d >= r) return 0;
        double dy = r - d - 0.5;
        return r - (int) Math.round(Math.sqrt(r * r - dy * dy));
    }

    public static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    public static void draw(GuiGraphics g, int x, int y) {
        Font font = Minecraft.getInstance().font;
        frame(g, x, y, WIDTH, HEIGHT);
        g.drawString(font, Config.title, x + 8, y + 7, 0xFFFFFFFF);
        g.fill(x + 8, y + 19, x + WIDTH - 8, y + 20, BORDER);

        round(g, x + 8, y + 25, 36, 36, 5, BOX, BORDER);
        g.pose().pushMatrix();
        g.pose().translate(x + 10, y + 27);
        g.pose().scale(2, 2);
        g.renderItem(Auction.item, 0, 0);
        g.pose().popMatrix();

        String name = Auction.item.getHoverName().getString() + " x" + Auction.item.getCount();
        g.drawString(font, font.plainSubstrByWidth(name, WIDTH - 58), x + 50, y + 28, 0xFFFFFFFF);
        g.drawString(font, Auction.running ? "● LIVE" : "● ENDE", x + 50, y + 40,
                Auction.running ? 0xFFFF5555 : 0xFFAAAAAA);
        if (Config.showWorth) g.drawString(font, "Wert " + Auction.worth, x + 50, y + 51, 0xFFDDDDDD);

        List<Map.Entry<String, Double>> top = Auction.ranking();
        long s = Auction.secondsLeft();
        g.drawString(font, "ZEIT", x + 8, y + 68, 0xFFCCCCCC);
        g.drawString(font, Auction.running ? "HÖCHSTGEBOT" : "VERKAUFT AN", x + 96, y + 68, 0xFFCCCCCC);
        big(g, font, String.format("%02d:%02d", s / 60, s % 60), x + 8, y + 79,
                s <= 10 ? 0xFFFF5555 : 0xFFFFFFFF);
        big(g, font, top.isEmpty() ? "-" : Auction.format(top.get(0).getValue()), x + 96, y + 79, 0xFF7CFF9B);
        String leader = top.isEmpty() ? "noch niemand" : top.get(0).getKey();
        g.drawString(font, font.plainSubstrByWidth(leader, WIDTH - 104), x + 96, y + 98, 0xFF7CE8FF);

        round(g, x + 8, y + 108, WIDTH - 16, HEIGHT - 112, 4, BOX, BOX);
        for (int i = 0; i < Math.min(Config.top, top.size()); i++) {
            String amount = Auction.format(top.get(i).getValue());
            int ly = y + 111 + i * 9;
            g.drawString(font, (i + 1) + ". " + top.get(i).getKey(), x + 11, ly, i == 0 ? 0xFFFFDD55 : 0xFFDDDDDD);
            g.drawString(font, amount, x + WIDTH - 11 - font.width(amount), ly, 0xFF7CFF9B);
        }
    }

    private static void big(GuiGraphics g, Font font, String text, int x, int y, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(2, 2);
        g.drawString(font, text, 0, 0, color);
        g.pose().popMatrix();
    }
}
