package com.enchantedwisp.murk.config.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MurkSettingsScreen extends Screen {
    private static final int HEADER_HEIGHT = 34;
    private static final int FOOTER_HEIGHT = 36;
    private static final int LINE_COLOR = 0x40FFFFFF;

    private final Screen parent;
    private final List<SettingsPage> pages;
    private final Runnable saveAction;
    private final String version;

    private int selectedPage;
    private double sidebarScroll;

    public MurkSettingsScreen(Screen parent, Component title, String version, List<SettingsPage> pages, Runnable saveAction) {
        super(title);
        this.parent = parent;
        this.version = version;
        this.pages = pages;
        this.saveAction = saveAction;
    }

    private int sidebarWidth() {
        return Math.max(110, Math.min(150, width / 4));
    }

    @Override
    protected void init() {
        int sidebarWidth = sidebarWidth();
        int panelX = sidebarWidth + 1;
        int panelWidth = width - panelX;
        int panelTop = HEADER_HEIGHT;
        int panelBottom = height - FOOTER_HEIGHT;

        addRenderableWidget(new Sidebar(0, panelTop, sidebarWidth, panelBottom - panelTop));

        if (!pages.isEmpty()) {
            addRenderableWidget(new SettingsList(minecraft, font, panelX, panelTop, panelWidth, panelBottom - panelTop, pages.get(selectedPage)));
        }

        int buttonsCenter = panelX + panelWidth / 2;
        int buttonY = height - FOOTER_HEIGHT + (FOOTER_HEIGHT - 20) / 2;
        addRenderableWidget(Button.builder(Component.literal("Reset"), button -> resetPage())
                .bounds(buttonsCenter - 154, buttonY, 150, 20)
                .tooltip(Tooltip.create(Component.literal("Reset every setting on this page to its default.")))
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(buttonsCenter + 4, buttonY, 150, 20)
                .build());
    }

    private void resetPage() {
        if (pages.isEmpty()) return;
        pages.get(selectedPage).reset();
        rebuildWidgets();
    }

    private void selectPage(int index) {
        if (index == selectedPage) return;
        selectedPage = index;
        rebuildWidgets();
    }

    @Override
    public void onClose() {
        saveAction.run();
        minecraft.setScreen(parent);
    }

    private void renderPanels(GuiGraphics graphics) {
        renderBackground(graphics);
        int sidebarWidth = sidebarWidth();
        int top = HEADER_HEIGHT;
        int bottom = height - FOOTER_HEIGHT;
        graphics.fill(0, top, sidebarWidth, bottom, 0x70000000);
        graphics.fill(sidebarWidth + 1, top, width, bottom, 0x40000000);
        graphics.hLine(0, width, top - 1, LINE_COLOR);
        graphics.hLine(0, width, bottom, LINE_COLOR);
        graphics.vLine(sidebarWidth, top - 1, bottom, LINE_COLOR);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderPanels(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        int textY = (HEADER_HEIGHT - font.lineHeight) / 2;
        graphics.drawString(font, title, 8, textY, 0xFFFFFFFF);
        if (!version.isEmpty()) {
            String text = "v" + version;
            graphics.drawString(font, text, width - 8 - font.width(text), textY, 0xFFA0A0A0);
        }
    }

    private final class Sidebar extends AbstractWidget {
        private static final int ROW = 16;

        private record Row(int page, String text, int top, int height) {
            boolean isDivider() {
                return page < 0;
            }
        }

        private final List<Row> rows = new ArrayList<>();
        private int contentHeight;

        private Sidebar(int x, int y, int width, int height) {
            super(x, y, width, height, Component.literal("Categories"));
            buildRows();
            clampScroll();
        }

        private void buildRows() {
            int y = 2;
            String group = null;
            for (int i = 0; i < pages.size(); i++) {
                SettingsPage page = pages.get(i);
                if (page.group() != null && !Objects.equals(page.group(), group)) {
                    group = page.group();
                    rows.add(new Row(-1, group, y, ROW));
                    y += ROW;
                }
                rows.add(new Row(i, page.name(), y, ROW));
                y += ROW;
            }
            contentHeight = y + 2;
        }

        private void clampScroll() {
            double max = Math.max(0, contentHeight - height);
            sidebarScroll = Math.max(0, Math.min(max, sidebarScroll));
        }

        private int getRight() {
            return getX() + width;
        }

        private int getBottom() {
            return getY() + height;
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int left = getX();
            int right = getRight();
            graphics.enableScissor(left, getY(), right, getBottom());
            for (Row row : rows) {
                int top = getY() + row.top() - (int) sidebarScroll;
                if (top + row.height() < getY() || top > getBottom()) continue;

                if (row.isDivider()) {
                    int textWidth = font.width(row.text());
                    int center = left + width / 2;
                    int lineY = top + ROW / 2;
                    graphics.hLine(left + 4, center - textWidth / 2 - 5, lineY, 0xA0FFFFFF);
                    graphics.hLine(center + textWidth / 2 + 4, right - 5, lineY, 0xA0FFFFFF);
                    graphics.drawCenteredString(font, row.text(), center, top + (ROW - font.lineHeight) / 2 + 1, 0xFFE0E0E0);
                    continue;
                }

                boolean selected = row.page() == selectedPage;
                boolean hovered = isHovered() && mouseY >= top && mouseY < top + row.height();
                if (selected) {
                    graphics.fill(left, top, right, top + row.height(), 0x806B2E8A);
                } else if (hovered) {
                    graphics.fill(left, top, right, top + row.height(), 0x30FFFFFF);
                }
                graphics.drawString(font, row.text(), left + 6, top + (ROW - font.lineHeight) / 2 + 1, selected ? 0xFFFFFFFF : 0xFFD0D0D0);

            }
            graphics.disableScissor();
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            double localY = mouseY - getY() + sidebarScroll;
            for (Row row : rows) {
                if (!row.isDivider() && localY >= row.top() && localY < row.top() + row.height()) {
                    selectPage(row.page());
                    return;
                }
            }
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
            if (!isMouseOver(mouseX, mouseY) || contentHeight <= height) return false;
            sidebarScroll -= scrollY * ROW;
            clampScroll();
            return true;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            if (!pages.isEmpty()) {
                output.add(NarratedElementType.TITLE, Component.literal("Category: " + pages.get(selectedPage).name()));
            }
        }
    }
}
