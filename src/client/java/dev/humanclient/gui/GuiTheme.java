package dev.humanclient.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shared colors and panel geometry for the original Human Client interface. */
public final class GuiTheme {
	public static final int BACKGROUND = 0xC009101A;
	public static final int PANEL_TOP = 0xF222B0C8;
	public static final int PANEL_BOTTOM = 0xF1111827;
	public static final int ACCENT = 0xFF5CE1E6;
	public static final int TEXT = 0xFFF4F7FB;
	public static final int MUTED = 0xFF9AA7B8;
	public static final int SUCCESS = 0xFF65E6A5;
	public static final int WARNING = 0xFFFFB86B;
	public static final int DANGER = 0xFFFF6B7A;

	private GuiTheme() {
	}

	public static int panelX(int width) {
		return Math.max(8, (width - 380) / 2);
	}

	public static int panelY(int height) {
		return 16;
	}

	public static int panelWidth(int width) {
		return Math.min(380, width - 16);
	}

	public static int panelHeight(int height) {
		return Math.max(160, height - 32);
	}

	public static void drawPanel(GuiGraphicsExtractor graphics, int width, int height) {
		int x = panelX(width);
		int y = panelY(height);
		int panelWidth = panelWidth(width);
		int panelHeight = panelHeight(height);
		graphics.fill(0, 0, width, height, BACKGROUND);
		graphics.fillGradient(x, y, x + panelWidth, y + panelHeight, PANEL_TOP, PANEL_BOTTOM);
		graphics.outline(x, y, panelWidth, panelHeight, ACCENT);
		graphics.fill(x + 14, y + 38, x + panelWidth - 14, y + 40, ACCENT);
	}
}
