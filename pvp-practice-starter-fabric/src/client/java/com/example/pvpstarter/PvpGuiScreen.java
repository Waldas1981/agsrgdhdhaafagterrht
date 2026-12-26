package com.example.pvpstarter;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * A small, original draggable GUI for the PvP practice starter.
 *
 * <p>This screen is intentionally read-only: it does not inspect entities,
 * send packets, alter attacks, or change the world. The text is a practice
 * guide, not a combat-assist feature.</p>
 */
public final class PvpGuiScreen extends Screen {
    private static final int WINDOW_WIDTH = 460;
    private static final int WINDOW_HEIGHT = 320;
    private static final int SIDEBAR_WIDTH = 122;
    private static final int HEADER_HEIGHT = 34;

    private static final int PANEL = 0xF0101820;
    private static final int HEADER = 0xF0242435;
    private static final int SIDEBAR = 0xF0181C28;
    private static final int BORDER = 0xFF3A4152;
    private static final int ROW = 0xFF222B3A;
    private static final int ROW_HOVER = 0xFF354457;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFFB8C0D0;
    private static final int ACCENT = 0xFF80C8A0;

    private enum Page {
        HOME,
        ALL_PVP,
        SWORD_PVP
    }

    private Page page = Page.HOME;
    private int windowX;
    private int windowY;
    private boolean positionInitialized;
    private boolean dragging;
    private double dragOffsetX;
    private double dragOffsetY;

    public PvpGuiScreen() {
        super(Component.literal("PvP Practice"));
    }

    @Override
    protected void init() {
        if (!positionInitialized) {
            windowX = Math.max(0, (this.width - WINDOW_WIDTH) / 2);
            windowY = Math.max(0, (this.height - WINDOW_HEIGHT) / 2);
            positionInitialized = true;
        } else {
            windowX = clamp(windowX, 0, Math.max(0, this.width - WINDOW_WIDTH));
            windowY = clamp(windowY, 0, Math.max(0, this.height - WINDOW_HEIGHT));
        }
        dragging = false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractTransparentBackground(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawWindow(graphics, mouseX, mouseY);
    }

    private void drawWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = windowX;
        int y = windowY;

        graphics.fill(x, y, x + WINDOW_WIDTH, y + WINDOW_HEIGHT, PANEL);
        graphics.fill(x, y, x + WINDOW_WIDTH, y + HEADER_HEIGHT, HEADER);
        graphics.fill(x, y + HEADER_HEIGHT, x + SIDEBAR_WIDTH, y + WINDOW_HEIGHT, SIDEBAR);
        graphics.fill(x + SIDEBAR_WIDTH, y + HEADER_HEIGHT, x + SIDEBAR_WIDTH + 1, y + WINDOW_HEIGHT, BORDER);

        text(graphics, "PvP PRACTICE", x + 12, y + 10, TEXT);
        text(graphics, "X", x + WINDOW_WIDTH - 22, y + 10, MUTED);

        boolean pvpHover = inside(mouseX, mouseY, x + 8, y + HEADER_HEIGHT + 12,
                x + SIDEBAR_WIDTH - 8, y + HEADER_HEIGHT + 44);
        graphics.fill(x + 8, y + HEADER_HEIGHT + 12, x + SIDEBAR_WIDTH - 8,
                y + HEADER_HEIGHT + 44, pvpHover ? ROW_HOVER : ROW);
        text(graphics, "PvP", x + 18, y + HEADER_HEIGHT + 22, ACCENT);
        text(graphics, "category", x + 18, y + HEADER_HEIGHT + 34, MUTED);

        int contentX = contentX();
        int contentY = contentY();
        int contentWidth = contentWidth();

        switch (page) {
            case HOME -> drawHome(graphics, mouseX, mouseY, contentX, contentY, contentWidth);
            case ALL_PVP -> drawAllPvp(graphics, mouseX, mouseY, contentX, contentY, contentWidth);
            case SWORD_PVP -> drawSwordPvp(graphics, contentX, contentY);
        }

        text(graphics, "Drag title bar to move  |  Esc to close", x + 12, y + WINDOW_HEIGHT - 18, MUTED);
    }

    private void drawHome(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int x, int y, int width) {
        text(graphics, "PvP", x, y, ACCENT);
        text(graphics, "Safe practice and techniques", x, y + 18, MUTED);

        int rowY = y + 48;
        boolean hovered = inside(mouseX, mouseY, x, rowY, x + width, rowY + 54);
        row(graphics, x, rowY, width, 54, "PvP", "Open the PvP category", hovered);
        text(graphics, "Read only - no combat assists", x, y + 122, MUTED);
    }

    private void drawAllPvp(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int x, int y, int width) {
        text(graphics, "< Back", x, y, MUTED);
        text(graphics, "All PvP", x, y + 28, ACCENT);
        text(graphics, "Choose a practice category", x, y + 46, MUTED);

        int rowY = y + 70;
        boolean hovered = inside(mouseX, mouseY, x, rowY, x + width, rowY + 54);
        row(graphics, x, rowY, width, 54, "Sword PvP", "Attacks, crits and knockback", hovered);
        text(graphics, "More categories can be added later.", x, y + 142, MUTED);
    }

    private void drawSwordPvp(GuiGraphicsExtractor graphics, int x, int y) {
        text(graphics, "< All PvP", x, y, MUTED);
        text(graphics, "Sword PvP", x, y + 28, ACCENT);

        tip(graphics, x, y + 54, "Attack timing", "Wait for a full charge; early hits are weak.");
        tip(graphics, x, y + 96, "Critical hits", "Jump, then hit while falling; stop sprinting.");
        tip(graphics, x, y + 138, "Knockback and spacing", "Sprint hits push; strafe to control distance.");
        tip(graphics, x, y + 180, "Defense", "Use a shield; avoid blind clicking.");
        text(graphics, "Java Edition notes; server rules may differ.", x, y + 222, MUTED);
    }

    private void tip(GuiGraphicsExtractor graphics, int x, int y, String title, String description) {
        text(graphics, title, x, y, TEXT);
        text(graphics, description, x, y + 16, MUTED);
    }

    private void row(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
            String title, String subtitle, boolean hovered) {
        graphics.fill(x, y, x + width, y + height, hovered ? ROW_HOVER : ROW);
        text(graphics, title, x + 12, y + 10, TEXT);
        text(graphics, subtitle, x + 12, y + 30, MUTED);
    }

    private void text(GuiGraphicsExtractor graphics, String value, int x, int y, int color) {
        graphics.text(this.font, Component.literal(value), x, y, color);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();
        int x = windowX;
        int y = windowY;

        if (inside(mouseX, mouseY, x + WINDOW_WIDTH - 30, y + 4, x + WINDOW_WIDTH - 6, y + 28)) {
            Minecraft.getInstance().gui.setScreen(null);
            return true;
        }

        if (inside(mouseX, mouseY, x, y, x + WINDOW_WIDTH, y + HEADER_HEIGHT)) {
            dragging = true;
            dragOffsetX = mouseX - x;
            dragOffsetY = mouseY - y;
            return true;
        }

        if (inside(mouseX, mouseY, x + 8, y + HEADER_HEIGHT + 12,
                x + SIDEBAR_WIDTH - 8, y + HEADER_HEIGHT + 44)) {
            page = Page.ALL_PVP;
            return true;
        }

        int contentX = contentX();
        int contentY = contentY();
        int contentWidth = contentWidth();

        if (page == Page.HOME && inside(mouseX, mouseY, contentX, contentY + 48,
                contentX + contentWidth, contentY + 102)) {
            page = Page.ALL_PVP;
            return true;
        }

        if ((page == Page.ALL_PVP || page == Page.SWORD_PVP)
                && inside(mouseX, mouseY, contentX, contentY - 4, contentX + 90, contentY + 16)) {
            page = page == Page.SWORD_PVP ? Page.ALL_PVP : Page.HOME;
            return true;
        }

        if (page == Page.ALL_PVP && inside(mouseX, mouseY, contentX, contentY + 70,
                contentX + contentWidth, contentY + 124)) {
            page = Page.SWORD_PVP;
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            windowX = clamp((int) Math.round(event.x() - dragOffsetX), 0,
                    Math.max(0, this.width - WINDOW_WIDTH));
            windowY = clamp((int) Math.round(event.y() - dragOffsetY), 0,
                    Math.max(0, this.height - WINDOW_HEIGHT));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    private int contentX() {
        return windowX + SIDEBAR_WIDTH + 16;
    }

    private int contentY() {
        return windowY + HEADER_HEIGHT + 16;
    }

    private int contentWidth() {
        return WINDOW_WIDTH - SIDEBAR_WIDTH - 32;
    }

    private static boolean inside(double x, double y, int left, int top, int right, int bottom) {
        return x >= left && x < right && y >= top && y < bottom;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }
}
