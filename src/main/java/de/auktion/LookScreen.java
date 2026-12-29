package de.auktion;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LookScreen extends Screen {
    private static final int W = 220, H = 150;
    private static final String[] NAMES = {"Dunkelrot", "Blau", "Grün", "Lila", "Gold", "Grau"};
    private static final int[] COLORS = {0xB3121F, 0x1F6FD0, 0x1F9A45, 0x7B2FBF, 0xC8941A, 0x6A6A6A};
    private int left, top;

    public LookScreen() { super(Component.literal("Größe und Farbe")); }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = Math.max(2, (height - H) / 2);
        addRenderableWidget(new RedButton(left + 8, top + 34, 40, "-", () -> Config.scale = Math.max(50, Config.scale - 10)));
        addRenderableWidget(new RedButton(left + 172, top + 34, 40, "+", () -> Config.scale = Math.min(200, Config.scale + 10)));
        for (int i = 0; i < NAMES.length; i++) {
            int color = COLORS[i];
            addRenderableWidget(new RedButton(left + 8 + (i % 3) * 70, top + 60 + (i / 3) * 22, 64, NAMES[i], () -> {
                Config.color = color;
                Panel.applyColor();
                rebuildWidgets();
            }));
        }
        EditBox hex = new EditBox(font, left + 100, top + 106, 112, 16, Component.literal("Farbcode"));
        hex.setMaxLength(6);
        hex.setValue(String.format("%06X", Config.color));
        hex.setResponder(s -> {
            if (s.matches("[0-9a-fA-F]{6}")) {
                Config.color = Integer.parseInt(s, 16);
                Panel.applyColor();
            }
        });
        addRenderableWidget(hex);
        addRenderableWidget(new RedButton(left + 8, top + 126, 204, "Zurück",
                () -> minecraft.setScreen(new SettingsScreen())));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Panel.frame(g, left, top, W, H);
        g.drawString(font, "Größe und Farbe", left + 8, top + 8, 0xFFFFFFFF);
        g.drawString(font, "Größe der Anzeige im Spiel", left + 8, top + 22, 0xFFCCCCCC);
        g.drawCenteredString(font, Config.scale + " %", left + W / 2, top + 39, 0xFFFFFFFF);
        g.drawString(font, "Farbcode (Hex)", left + 8, top + 110, 0xFFCCCCCC);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
