package com.apollyondoomshield.client;

import com.apollyondoomshield.data.ProtectionState;
import com.apollyondoomshield.network.NetworkHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ShieldScreen extends Screen {
    private static final int ROW_HEIGHT = 30;
    private static final int LIST_TOP = 96;
    private static final int BOTTOM_MARGIN = 64;
    private static final int TAB_HEIGHT = 20;
    private static final int SEARCH_HEIGHT = 20;

    private final List<ItemInfo> allItems = new ArrayList<>();
    private final Comparator<ItemInfo> itemOrder = Comparator
            .comparing(ItemInfo::name, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(ItemInfo::idString);

    private ItemList list;
    private EditBox searchBox;
    private Button addedTab;
    private Button unaddedTab;
    private Button inertButton;
    private boolean showAdded;
    private long lastVersion = -1;
    private int filteredCount;
    private int totalAdded;
    private int totalUnadded;
    private int panelLeft;
    private int panelWidth;
    private int listTop;
    private int listBottom;

    public ShieldScreen() {
        super(Component.translatable("screen.apollyon_doom_shield.title"));
    }

    @Override
    protected void init() {
        super.init();
        this.showAdded = !ProtectionState.getIds().isEmpty();
        this.panelWidth = Math.min(400, this.width - 40);
        this.panelLeft = (this.width - this.panelWidth) / 2;
        this.listTop = LIST_TOP;
        this.listBottom = Math.max(this.listTop + ROW_HEIGHT, this.height - BOTTOM_MARGIN);

        this.allItems.clear();
        for (Map.Entry<ResourceKey<Item>, Item> entry : ForgeRegistries.ITEMS.getEntries()) {
            Item item = entry.getValue();
            if (item == Items.AIR) {
                continue;
            }
            ResourceLocation id = entry.getKey().location();
            String idString = id.toString();
            String name = new ItemStack(item).getHoverName().getString();
            this.allItems.add(new ItemInfo(
                    item,
                    id,
                    idString,
                    name,
                    name.toLowerCase(Locale.ROOT),
                    idString.toLowerCase(Locale.ROOT),
                    new ItemStack(item)
            ));
        }
        this.allItems.sort(this.itemOrder);

        int tabY = 56;
        int tabWidth = (this.panelWidth - 4) / 2;
        this.addedTab = Button.builder(Component.translatable("screen.apollyon_doom_shield.tab.added", 0), b -> this.setTab(true))
                .bounds(this.panelLeft, tabY, tabWidth, TAB_HEIGHT)
                .build();
        this.unaddedTab = Button.builder(Component.translatable("screen.apollyon_doom_shield.tab.unadded", 0), b -> this.setTab(false))
                .bounds(this.panelLeft + tabWidth + 4, tabY, tabWidth, TAB_HEIGHT)
                .build();
        int inertButtonWidth = Math.min(240, this.panelWidth);
        this.inertButton = Button.builder(Component.empty(), b -> NetworkHandler.setInertCurios(!ProtectionState.isInertCurios()))
                .bounds(
                        this.panelLeft + (this.panelWidth - inertButtonWidth) / 2,
                        this.height - 58,
                        inertButtonWidth,
                        TAB_HEIGHT
                )
                .build();

        this.list = new ItemList(this.minecraft, this.width, this.height, this.listTop, this.listBottom, ROW_HEIGHT);
        this.addRenderableWidget(this.list);
        this.addRenderableWidget(this.addedTab);
        this.addRenderableWidget(this.unaddedTab);
        this.addRenderableWidget(this.inertButton);

        this.searchBox = new EditBox(
                this.font,
                this.panelLeft,
                30,
                this.panelWidth,
                SEARCH_HEIGHT,
                Component.translatable("screen.apollyon_doom_shield.search")
        );
        this.searchBox.setHint(Component.translatable("screen.apollyon_doom_shield.search").withStyle(ChatFormatting.GRAY));
        this.searchBox.setMaxLength(100);
        this.searchBox.setResponder(value -> this.refreshList());
        this.addRenderableWidget(this.searchBox);
        this.setInitialFocus(this.searchBox);

        this.refreshList();
        this.lastVersion = ProtectionState.getVersion();
        NetworkHandler.requestSync();
    }

    private void setTab(boolean added) {
        if (this.showAdded != added) {
            this.showAdded = added;
            this.refreshList();
        }
    }

    private void refreshList() {
        if (this.list == null || this.searchBox == null) {
            return;
        }
        String query = this.searchBox.getValue().trim().toLowerCase(Locale.ROOT);
        List<ItemInfo> filtered = new ArrayList<>();
        int added = 0;
        for (ItemInfo info : this.allItems) {
            boolean isAdded = ProtectionState.containsId(info.id());
            if (isAdded) {
                added++;
            }
            if (isAdded != this.showAdded) {
                continue;
            }
            if (!query.isEmpty() && !info.searchName().contains(query) && !info.searchId().contains(query)) {
                continue;
            }
            filtered.add(info);
        }
        this.totalAdded = added;
        this.totalUnadded = this.allItems.size() - added;
        this.filteredCount = filtered.size();
        this.list.setInfos(filtered);
        this.addedTab.setMessage(Component.translatable("screen.apollyon_doom_shield.tab.added", this.totalAdded)
                .withStyle(this.showAdded ? ChatFormatting.GREEN : ChatFormatting.WHITE));
        this.unaddedTab.setMessage(Component.translatable("screen.apollyon_doom_shield.tab.unadded", this.totalUnadded)
                .withStyle(this.showAdded ? ChatFormatting.WHITE : ChatFormatting.GREEN));
        this.updateInertButton();
    }

    @Override
    public void tick() {
        super.tick();
        long version = ProtectionState.getVersion();
        if (version != this.lastVersion) {
            this.lastVersion = version;
            this.refreshList();
        }
    }

    private void updateInertButton() {
        if (this.inertButton == null) {
            return;
        }
        this.inertButton.setMessage(Component.translatable(
                ProtectionState.isInertCurios()
                        ? "screen.apollyon_doom_shield.inert_curios.on"
                        : "screen.apollyon_doom_shield.inert_curios.off"
        ));
    }

    private void toggle(ItemInfo info) {
        boolean add = !ProtectionState.containsId(info.id());
        NetworkHandler.setProtection(info.id(), add);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFF);
        guiGraphics.drawString(
                this.font,
                Component.translatable("screen.apollyon_doom_shield.results", this.filteredCount),
                this.panelLeft,
                80,
                0xAAAAAA
        );
        if (this.filteredCount == 0) {
            guiGraphics.drawCenteredString(
                    this.font,
                    Component.translatable("screen.apollyon_doom_shield.empty"),
                    this.width / 2,
                    (this.listTop + this.listBottom) / 2,
                    0xAAAAAA
            );
        }
        guiGraphics.drawCenteredString(
                this.font,
                Component.translatable("screen.apollyon_doom_shield.footer"),
                this.width / 2,
                this.height - 20,
                0x888888
        );
        if (this.inertButton != null && this.inertButton.isMouseOver(mouseX, mouseY)) {
            Component tooltip = Component.translatable("screen.apollyon_doom_shield.inert_curios.tooltip");
            List<FormattedCharSequence> lines = this.font.split(tooltip, 240);
            guiGraphics.renderTooltip(this.font, lines, mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record ItemInfo(
            Item item,
            ResourceLocation id,
            String idString,
            String name,
            String searchName,
            String searchId,
            ItemStack icon
    ) {
    }

    private final class ItemList extends ObjectSelectionList<ItemList.ItemEntry> {
        private ItemList(Minecraft minecraft, int width, int height, int y0, int y1, int itemHeight) {
            super(minecraft, width, height, y0, y1, itemHeight);
        }

        private void setInfos(List<ItemInfo> infos) {
            List<ItemEntry> entries = new ArrayList<>(infos.size());
            for (ItemInfo info : infos) {
                entries.add(new ItemEntry(info));
            }
            this.replaceEntries(entries);
        }

        @Override
        public int getRowWidth() {
            return ShieldScreen.this.panelWidth;
        }

        @Override
        public int getScrollbarPosition() {
            return ShieldScreen.this.panelLeft + ShieldScreen.this.panelWidth + 6;
        }

        @Override
        public int getRowLeft() {
            return ShieldScreen.this.panelLeft;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            // Only clicks inside the list viewport belong to rows. Clicks on the tabs
            // above or the mode button below must fall through to Screen's normal
            // button dispatch instead of being swallowed by an off-screen row lookup.
            if (button == 0 && this.isMouseOver(mouseX, mouseY)) {
                ItemEntry entry = this.getEntryAtPosition(mouseX, mouseY);
                if (entry != null) {
                    ShieldScreen.this.toggle(entry.info);
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        private final class ItemEntry extends ObjectSelectionList.Entry<ItemEntry> {
            private final ItemInfo info;

            private ItemEntry(ItemInfo info) {
                this.info = info;
            }

            @Override
            public Component getNarration() {
                return Component.literal(this.info.name());
            }

            @Override
            public void render(
                    GuiGraphics guiGraphics,
                    int index,
                    int top,
                    int left,
                    int width,
                    int height,
                    int mouseX,
                    int mouseY,
                    boolean hovering,
                    float partialTick
            ) {
                if (hovering) {
                    guiGraphics.fill(left, top, left + width, top + height, 0x30FFFFFF);
                }
                guiGraphics.renderItem(this.info.icon(), left + 2, top + (height - 16) / 2);
                int textX = left + 24;
                int actionWidth = 40;
                int maxTextWidth = Math.max(16, width - 24 - actionWidth - 8);
                guiGraphics.drawString(
                        ShieldScreen.this.font,
                        ShieldScreen.this.font.plainSubstrByWidth(this.info.name(), maxTextWidth),
                        textX,
                        top + 3,
                        0xFFFFFF,
                        false
                );
                guiGraphics.drawString(
                        ShieldScreen.this.font,
                        ShieldScreen.this.font.plainSubstrByWidth(this.info.idString(), maxTextWidth),
                        textX,
                        top + 15,
                        0xAAAAAA,
                        false
                );
                boolean added = ProtectionState.containsId(this.info.id());
                Component action = Component.translatable(
                                added
                                        ? "screen.apollyon_doom_shield.button.remove"
                                        : "screen.apollyon_doom_shield.button.add"
                        )
                        .withStyle(added ? ChatFormatting.RED : ChatFormatting.GREEN);
                int actionX = left + width - ShieldScreen.this.font.width(action) - 6;
                guiGraphics.drawString(
                        ShieldScreen.this.font,
                        action,
                        actionX,
                        top + (height - 8) / 2,
                        0xFFFFFF,
                        false
                );
            }
        }
    }
}
