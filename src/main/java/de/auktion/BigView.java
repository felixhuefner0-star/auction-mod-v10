package de.auktion;

import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Große Ansicht der laufenden Auktion im Menü. */
public final class BigView {
    public static final int WIDTH = 320;
    public static final int HEIGHT = 220;

    public static void draw(GuiGraphics g, int x, int y) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        Panel.frame(g, x, y, WIDTH, HEIGHT);

        // Kopfzeile
        g.drawString(font, font.plainSubstrByWidth(Config.title, 200), x + 10, y + 9, 0xFFFFFFFF);
        String state = Auction.running ? "● LIVE" : "● BEENDET";
        g.drawString(font, state, x + 10, y + 22, Auction.running ? 0xFFFF5555 : 0xFFAAAAAA);
        if (mc.player != null) {
            String hint = "/pay " + mc.player.getName().getString() + " <Betrag>";
            g.drawString(font, font.plainSubstrByWidth(hint, 180), x + 72, y + 22, 0xFFCCCCCC);
        }
        long s = Auction.secondsLeft();
        String time = String.format("%02d:%02d", s / 60, s % 60);
        big(g, font, time, x + WIDTH - 10 - font.width(time) * 2, y + 11, 2,
                Auction.running && s <= 10 ? 0xFFFF5555 : 0xFFFFFFFF);
        g.fill(x + 10, y + 34, x + WIDTH - 10, y + 36, Panel.BOX);
        g.fill(x + 10, y + 34, x + 10 + Math.round((WIDTH - 20) * Auction.progress()), y + 36, Panel.BORDER);

        // Item links
        Panel.round(g, x + 8, y + 42, 112, 148, 6, Panel.BOX, Panel.BORDER);
        g.pose().pushMatrix();
        g.pose().translate(x + 32, y + 56);
        g.pose().scale(4, 4);
        g.renderItem(Auction.item, 0, 0);
        g.pose().popMatrix();
        String name = font.plainSubstrByWidth(Auction.item.getHoverName().getString(), 104);
        g.drawCenteredString(font, name, x + 64, y + 134, 0xFFFFFFFF);
        g.drawCenteredString(font, "x" + Auction.item.getCount(), x + 64, y + 148, 0xFFFFDD55);
        if (Config.showWorth) {
            g.drawCenteredString(font, font.plainSubstrByWidth("Wert " + Auction.worth, 104), x + 64, y + 166, 0xFFDDDDDD);
        }

        // Führender und Rangliste rechts
        List<Map.Entry<String, Double>> top = Auction.ranking();
        int rx = x + 126, rw = WIDTH - 134;
        Panel.round(g, rx, y + 42, rw, 48, 6, Panel.BOX, 0xFFD9A520);
        g.drawString(font, Auction.running ? "HÖCHSTGEBOT" : "VERKAUFT AN", rx + 8, y + 48, 0xFFFFDD55);
        if (top.isEmpty()) {
            g.drawString(font, "Noch keine Zahlung", rx + 8, y + 66, 0xFFCCCCCC);
        } else {
            String amount = Auction.format(top.get(0).getValue());
            int aw = font.width(amount) * 2;
            g.drawString(font, font.plainSubstrByWidth(top.get(0).getKey(), rw - aw - 24), rx + 8, y + 66, 0xFFFFFFFF);
            big(g, font, amount, rx + rw - 8 - aw, y + 62, 2, 0xFF7CFF9B);
        }

        Panel.round(g, rx, y + 96, rw, 94, 6, Panel.BOX, Panel.BORDER);
        double sum = 0;
        for (Map.Entry<String, Double> e : top) sum += e.getValue();
        g.drawString(font, "Rangliste (" + top.size() + ")", rx + 8, y + 101, 0xFFFFFFFF);
        String total = "Gesamt " + Auction.format(sum);
        g.drawString(font, total, rx + rw - 8 - font.width(total), y + 101, 0xFFCCCCCC);
        for (int i = 0; i < Math.min(7, top.size()); i++) {
            String amount = Auction.format(top.get(i).getValue());
            int ly = y + 115 + i * 10;
            g.drawString(font, (i + 1) + ". " + top.get(i).getKey(), rx + 8, ly, i == 0 ? 0xFFFFDD55 : 0xFFDDDDDD);
            g.drawString(font, amount, rx + rw - 8 - font.width(amount), ly, 0xFF7CFF9B);
        }
    }

    private static void big(GuiGraphics g, Font font, String text, int x, int y, int factor, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(factor, factor);
        g.drawString(font, text, 0, 0, color);
        g.pose().popMatrix();
    }
}
