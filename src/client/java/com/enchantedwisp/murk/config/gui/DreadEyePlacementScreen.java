package com.enchantedwisp.murk.config.gui;

//? if >=1.21 {
import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.client.presence.DreadEyeOverlay;
import com.enchantedwisp.murk.client.presence.MurkTextures;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/**
 * Drag-to-place editor for the Dread eye. The eye's center is stored as an offset from the
 * bottom middle of the screen, so it keeps its spot relative to the hotbar at any window size
 * or GUI scale. Done keeps the new spot, Cancel / Escape puts the old one back.
 */
public class DreadEyePlacementScreen extends Screen {
    private static final int GUIDE_COLOR = 0x90FFFFFF;
    private static final int GUIDE_FILL = 0x30FFFFFF;
    private static final int HOVER_COLOR = 0xC0C080FF;
    private static final int DRAG_COLOR = 0xFFE0B0FF;

    private final Screen parent;
    private final int originalX;
    private final int originalY;

    private int offsetX;
    private int offsetY;
    private boolean dragging;
    private double grabX;
    private double grabY;

    public DreadEyePlacementScreen(Screen parent) {
        super(Component.literal("Dread Eye Placement"));
        this.parent = parent;
        MurkClientConfig config = MurkClientSettings.get();
        this.originalX = config.dreadEyeX;
        this.originalY = config.dreadEyeY;
        this.offsetX = originalX;
        this.offsetY = originalY;
    }

    @Override
    protected void init() {
        DreadEyeOverlay.setEditing(true);

        int buttonY = height / 2 - 10;
        int center = width / 2;
        addRenderableWidget(Button.builder(Component.literal("Reset"), button -> resetPosition())
                .bounds(center - 154, buttonY, 100, 20)
                .tooltip(Tooltip.create(Component.literal("Move the eye back between the health and hunger bars.")))
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(center - 50, buttonY, 100, 20)
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> apply())
                .bounds(center + 54, buttonY, 100, 20)
                .build());
    }

    private void resetPosition() {
        MurkClientConfig defaults = new MurkClientConfig();
        offsetX = defaults.dreadEyeX;
        offsetY = defaults.dreadEyeY;
    }

    private void apply() {
        MurkClientConfig config = MurkClientSettings.get();
        config.dreadEyeX = offsetX;
        config.dreadEyeY = offsetY;
        MurkClientSettings.save();
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void onClose() {
        // Cancel / Escape: keep the spot that was saved before the editor opened.
        MurkClientConfig config = MurkClientSettings.get();
        config.dreadEyeX = originalX;
        config.dreadEyeY = originalY;
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        DreadEyeOverlay.setEditing(false);
        super.removed();
    }

    private int eyeLeft() {
        return DreadEyeOverlay.eyeLeft(width, offsetX);
    }

    private int eyeTop() {
        return DreadEyeOverlay.eyeTop(height, offsetY);
    }

    private boolean isOverEye(double mouseX, double mouseY) {
        int size = MurkTextures.EYE_SIZE;
        int x = eyeLeft();
        int y = eyeTop();
        return mouseX >= x - 2 && mouseX < x + size + 2 && mouseY >= y - 2 && mouseY < y + size + 2;
    }

    // Moves the eye so its center sits under the given point, kept on screen.
    private void moveCenterTo(double centerX, double centerY) {
        int half = MurkTextures.EYE_SIZE / 2;
        int cx = (int) Math.round(Math.clamp(centerX, half, Math.max(half, width - half)));
        int cy = (int) Math.round(Math.clamp(centerY, half, Math.max(half, height - half)));
        offsetX = cx - width / 2;
        offsetY = Math.min(0, cy - height);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;

        int half = MurkTextures.EYE_SIZE / 2;
        if (isOverEye(event.x(), event.y())) {
            // Keep the spot under the cursor where it was grabbed.
            grabX = event.x() - (eyeLeft() + half);
            grabY = event.y() - (eyeTop() + half);
        } else {
            // Clicking anywhere else jumps the eye there.
            grabX = 0;
            grabY = 0;
            moveCenterTo(event.x(), event.y());
        }
        dragging = true;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging) {
            moveCenterTo(event.x() - grabX, event.y() - grabY);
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

    @Override
    public boolean keyPressed(KeyEvent event) {
        // Arrow keys nudge the eye one pixel.
        int half = MurkTextures.EYE_SIZE / 2;
        int cx = eyeLeft() + half;
        int cy = eyeTop() + half;
        switch (event.key()) {
            case InputConstants.KEY_LEFT -> { moveCenterTo(cx - 1, cy); return true; }
            case InputConstants.KEY_RIGHT -> { moveCenterTo(cx + 1, cy); return true; }
            case InputConstants.KEY_UP -> { moveCenterTo(cx, cy - 1); return true; }
            case InputConstants.KEY_DOWN -> { moveCenterTo(cx, cy + 1); return true; }
            default -> { return super.keyPressed(event); }
        }
    }

    @Override
    //? if >=26.4 {
    public void extractBackground(GuiGraphicsExtractor graphics) {
    //?} else {
    /*public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    *///?}
        if (minecraft.level == null) {
            // Opened from the title screen: no HUD underneath, so use the normal menu background.
            //? if >=26.4 {
            super.extractBackground(graphics);
            //?} else {
            /*super.extractBackground(graphics, mouseX, mouseY, partialTick);
            *///?}
        } else {
            // In a world: keep the real HUD visible, just dim it a little.
            graphics.fill(0, 0, width, height, 0x50000000);
        }
    }

    @Override
    //? if >=26.4 {
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
    //?} else {
    /*public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    *///?}

        drawHudGuides(graphics);

        graphics.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Drag the eye, or click where it should go. Arrow keys nudge it."),
                width / 2, 26, 0xFFC0C0C0);
        if (!MurkClientSettings.get().dreadEyeEnabled) {
            graphics.centeredText(font, Component.literal("The Dread Eye is turned off in Visuals, so it won't show in game."),
                    width / 2, 38, 0xFFFF8080);
        }
        graphics.centeredText(font, Component.literal("Offset: " + offsetX + ", " + offsetY),
                width / 2, height / 2 + 16, 0xFFA0A0A0);

        int size = MurkTextures.EYE_SIZE;
        int x = eyeLeft();
        int y = eyeTop();
        boolean hovered = isOverEye(mouseX, mouseY);
        if (dragging || hovered) {
            drawOutline(graphics, x - 2, y - 2, size + 4, size + 4, dragging ? DRAG_COLOR : HOVER_COLOR);
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, MurkTextures.eyeSprite(MurkTextures.EYE_FRAMES - 1),
                x, y, size, size, ARGB.white(1.0f));
    }

    // Outlines of the vanilla hotbar, health row and hunger row, as a reference.
    private void drawHudGuides(GuiGraphicsExtractor graphics) {
        int left = width / 2 - 91;
        int right = width / 2 + 91;
        int hotbarTop = height - 22;
        int barsTop = height - 39;

        graphics.fill(left, hotbarTop, right, height, GUIDE_FILL);
        drawOutline(graphics, left, hotbarTop, 182, 22, GUIDE_COLOR);

        graphics.fill(left, barsTop, left + 81, barsTop + 9, 0x40FF4040);
        drawOutline(graphics, left, barsTop, 81, 9, GUIDE_COLOR);

        graphics.fill(right - 81, barsTop, right, barsTop + 9, 0x40C08040);
        drawOutline(graphics, right - 81, barsTop, 81, 9, GUIDE_COLOR);
    }

    private static void drawOutline(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
        graphics.horizontalLine(x, x + w - 1, y, color);
        graphics.horizontalLine(x, x + w - 1, y + h - 1, color);
        graphics.verticalLine(x, y, y + h - 1, color);
        graphics.verticalLine(x + w - 1, y, y + h - 1, color);
    }
}
//?} else {
/*import net.minecraft.util.Mth;
import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.client.presence.DreadEyeOverlay;
import com.enchantedwisp.murk.client.presence.MurkTextures;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/^*
 * Drag-to-place editor for the Dread eye. The eye's center is stored as an offset from the
 * bottom middle of the screen, so it keeps its spot relative to the hotbar at any window size
 * or GUI scale. Done keeps the new spot, Cancel / Escape puts the old one back.
 ^/
public class DreadEyePlacementScreen extends Screen {
    private static final int GUIDE_COLOR = 0x90FFFFFF;
    private static final int GUIDE_FILL = 0x30FFFFFF;
    private static final int HOVER_COLOR = 0xC0C080FF;
    private static final int DRAG_COLOR = 0xFFE0B0FF;

    private final Screen parent;
    private final int originalX;
    private final int originalY;

    private int offsetX;
    private int offsetY;
    private boolean dragging;
    private double grabX;
    private double grabY;

    public DreadEyePlacementScreen(Screen parent) {
        super(Component.literal("Dread Eye Placement"));
        this.parent = parent;
        MurkClientConfig config = MurkClientSettings.get();
        this.originalX = config.dreadEyeX;
        this.originalY = config.dreadEyeY;
        this.offsetX = originalX;
        this.offsetY = originalY;
    }

    @Override
    protected void init() {
        DreadEyeOverlay.setEditing(true);

        int buttonY = height / 2 - 10;
        int center = width / 2;
        addRenderableWidget(Button.builder(Component.literal("Reset"), button -> resetPosition())
                .bounds(center - 154, buttonY, 100, 20)
                .tooltip(Tooltip.create(Component.literal("Move the eye back between the health and hunger bars.")))
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(center - 50, buttonY, 100, 20)
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> apply())
                .bounds(center + 54, buttonY, 100, 20)
                .build());
    }

    private void resetPosition() {
        MurkClientConfig defaults = new MurkClientConfig();
        offsetX = defaults.dreadEyeX;
        offsetY = defaults.dreadEyeY;
    }

    private void apply() {
        MurkClientConfig config = MurkClientSettings.get();
        config.dreadEyeX = offsetX;
        config.dreadEyeY = offsetY;
        MurkClientSettings.save();
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void onClose() {
        // Cancel / Escape: keep the spot that was saved before the editor opened.
        MurkClientConfig config = MurkClientSettings.get();
        config.dreadEyeX = originalX;
        config.dreadEyeY = originalY;
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        DreadEyeOverlay.setEditing(false);
        super.removed();
    }

    private int eyeLeft() {
        return DreadEyeOverlay.eyeLeft(width, offsetX);
    }

    private int eyeTop() {
        return DreadEyeOverlay.eyeTop(height, offsetY);
    }

    private boolean isOverEye(double mouseX, double mouseY) {
        int size = MurkTextures.EYE_SIZE;
        int x = eyeLeft();
        int y = eyeTop();
        return mouseX >= x - 2 && mouseX < x + size + 2 && mouseY >= y - 2 && mouseY < y + size + 2;
    }

    // Moves the eye so its center sits under the given point, kept on screen.
    private void moveCenterTo(double centerX, double centerY) {
        int half = MurkTextures.EYE_SIZE / 2;
        int cx = (int) Math.round(Math.clamp(centerX, half, Math.max(half, width - half)));
        int cy = (int) Math.round(Math.clamp(centerY, half, Math.max(half, height - half)));
        offsetX = cx - width / 2;
        offsetY = Math.min(0, cy - height);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return false;

        int half = MurkTextures.EYE_SIZE / 2;
        if (isOverEye(mouseX, mouseY)) {
            // Keep the spot under the cursor where it was grabbed.
            grabX = mouseX - (eyeLeft() + half);
            grabY = mouseY - (eyeTop() + half);
        } else {
            // Clicking anywhere else jumps the eye there.
            grabX = 0;
            grabY = 0;
            moveCenterTo(mouseX, mouseY);
        }
        dragging = true;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            moveCenterTo(mouseX - grabX, mouseY - grabY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging && button == InputConstants.MOUSE_BUTTON_LEFT) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Arrow keys nudge the eye one pixel.
        int half = MurkTextures.EYE_SIZE / 2;
        int cx = eyeLeft() + half;
        int cy = eyeTop() + half;
        switch (keyCode) {
            case InputConstants.KEY_LEFT -> { moveCenterTo(cx - 1, cy); return true; }
            case InputConstants.KEY_RIGHT -> { moveCenterTo(cx + 1, cy); return true; }
            case InputConstants.KEY_UP -> { moveCenterTo(cx, cy - 1); return true; }
            case InputConstants.KEY_DOWN -> { moveCenterTo(cx, cy + 1); return true; }
            default -> { return super.keyPressed(keyCode, scanCode, modifiers); }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        if (minecraft.level == null) {
            // Opened from the title screen: no HUD underneath, so use the normal menu background.
            super.extractBackground(graphics);
        } else {
            // In a world: keep the real HUD visible, just dim it a little.
            graphics.fill(0, 0, width, height, 0x50000000);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractBackground(graphics);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        drawHudGuides(graphics);

        graphics.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Drag the eye, or click where it should go. Arrow keys nudge it."),
                width / 2, 26, 0xFFC0C0C0);
        if (!MurkClientSettings.get().dreadEyeEnabled) {
            graphics.centeredText(font, Component.literal("The Dread Eye is turned off in Visuals, so it won't show in game."),
                    width / 2, 38, 0xFFFF8080);
        }
        graphics.centeredText(font, Component.literal("Offset: " + offsetX + ", " + offsetY),
                width / 2, height / 2 + 16, 0xFFA0A0A0);

        int size = MurkTextures.EYE_SIZE;
        int x = eyeLeft();
        int y = eyeTop();
        boolean hovered = isOverEye(mouseX, mouseY);
        if (dragging || hovered) {
            drawOutline(graphics, x - 2, y - 2, size + 4, size + 4, dragging ? DRAG_COLOR : HOVER_COLOR);
        }
        float time = minecraft.player != null ? minecraft.player.tickCount + partialTick : 0.0f;
        DreadEyeOverlay.drawEye(graphics, MurkTextures.EYE_FRAMES - 1, x, y, 1.0f, time);
    }

    // Outlines of the vanilla hotbar, health row and hunger row, as a reference.
    private void drawHudGuides(GuiGraphicsExtractor graphics) {
        int left = width / 2 - 91;
        int right = width / 2 + 91;
        int hotbarTop = height - 22;
        int barsTop = height - 39;

        graphics.fill(left, hotbarTop, right, height, GUIDE_FILL);
        drawOutline(graphics, left, hotbarTop, 182, 22, GUIDE_COLOR);

        graphics.fill(left, barsTop, left + 81, barsTop + 9, 0x40FF4040);
        drawOutline(graphics, left, barsTop, 81, 9, GUIDE_COLOR);

        graphics.fill(right - 81, barsTop, right, barsTop + 9, 0x40C08040);
        drawOutline(graphics, right - 81, barsTop, 81, 9, GUIDE_COLOR);
    }

    private static void drawOutline(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
        graphics.horizontalLine(x, x + w - 1, y, color);
        graphics.horizontalLine(x, x + w - 1, y + h - 1, color);
        graphics.verticalLine(x, y, y + h - 1, color);
        graphics.verticalLine(x + w - 1, y, y + h - 1, color);
    }
}
*///?}
