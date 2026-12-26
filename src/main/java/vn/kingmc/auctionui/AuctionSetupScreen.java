package vn.kingmc.auctionui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class AuctionSetupScreen extends Screen {
    private static final int PANEL_W = 540;
    private static final int PANEL_H = 310;

    private final AuctionConfigState state = new AuctionConfigState();
    private int left;
    private int top;

    private EditBox itemIdField;
    private EditBox qtyField;
    private EditBox customTimeField;
    private EditBox customMinBidField;

    public AuctionSetupScreen() {
        super(Component.literal("Cài đặt đấu giá"));
    }

    public void applyPreset(String preset) {
        if ("elytra".equalsIgnoreCase(preset)) {
            state.itemId = "minecraft:elytra";
            state.itemDisplayName = "Elytra";
            state.quantity = 1;
            state.durationSeconds = 60;
            state.minBid = 0;
        }
    }

    @Override
    protected void init() {
        left = (this.width - PANEL_W) / 2;
        top = (this.height - PANEL_H) / 2;

        AuctionConfigState.Tab[] tabs = AuctionConfigState.Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            AuctionConfigState.Tab tab = tabs[i];
            int y = top + 42 + i * 38;
            addRenderableWidget(Button.builder(Component.literal(tab.label), btn -> {
                state.activeTab = tab;
                rebuildWidgets();
            }).bounds(left + 12, y, 116, 30).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Đóng"), btn -> onClose())
                .bounds(left + 12, top + PANEL_H - 36, 116, 26).build());

        if (state.activeTab == AuctionConfigState.Tab.SESSION) {
            initSessionControls();
        } else if (state.activeTab == AuctionConfigState.Tab.EFFECTS) {
            addRenderableWidget(Button.builder(
                    Component.literal("Pháo hoa: " + (state.fireworkEffect ? "BẬT" : "TẮT")),
                    btn -> {
                        state.fireworkEffect = !state.fireworkEffect;
                        rebuildWidgets();
                    }).bounds(left + 152, top + 64, 180, 24).build());
            addRenderableWidget(Button.builder(
                    Component.literal("Thông báo BossBar: " + (state.bossbarAnnounce ? "BẬT" : "TẮT")),
                    btn -> {
                        state.bossbarAnnounce = !state.bossbarAnnounce;
                        rebuildWidgets();
                    }).bounds(left + 152, top + 96, 220, 24).build());
        } else if (state.activeTab == AuctionConfigState.Tab.AUDIO) {
            addRenderableWidget(Button.builder(
                    Component.literal("Âm lượng: " + Math.round(state.soundVolume * 100) + "%"),
                    btn -> {
                        state.soundVolume = state.soundVolume >= 1.0f ? 0.0f : state.soundVolume + 0.25f;
                        rebuildWidgets();
                    }).bounds(left + 152, top + 64, 180, 24).build());
        } else if (state.activeTab == AuctionConfigState.Tab.INTERFACE) {
            addRenderableWidget(Button.builder(
                    Component.literal("Tooltip gọn: " + (state.compactTooltip ? "BẬT" : "TẮT")),
                    btn -> {
                        state.compactTooltip = !state.compactTooltip;
                        rebuildWidgets();
                    }).bounds(left + 152, top + 64, 180, 24).build());
        }
    }

    private void initSessionControls() {
        int contentX = left + 146;

        itemIdField = new EditBox(font, contentX + 74, top + 62, 225, 18, Component.literal("Item ID"));
        itemIdField.setMaxLength(128);
        itemIdField.setValue(state.itemId);
        addRenderableWidget(itemIdField);

        qtyField = new EditBox(font, contentX + 310, top + 62, 60, 18, Component.literal("Số lượng"));
        qtyField.setMaxLength(4);
        qtyField.setValue(String.valueOf(state.quantity));
        addRenderableWidget(qtyField);

        addRenderableWidget(Button.builder(Component.literal("Lấy từ tay"), btn -> {
            if (minecraft != null && minecraft.player != null) {
                ItemStack held = minecraft.player.getMainHandItem();
                if (!held.isEmpty()) {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(held.getItem());
                    state.itemId = id.toString();
                    state.itemDisplayName = held.getHoverName().getString();
                    state.quantity = held.getCount();
                    rebuildWidgets();
                }
            }
        }).bounds(contentX + 310, top + 84, 72, 18).build());

        int[] times = {30, 60, 120, 300};
        String[] timeLabels = {"30s", "1 phút", "2 phút", "5 phút"};
        for (int i = 0; i < times.length; i++) {
            int val = times[i];
            addRenderableWidget(Button.builder(Component.literal(timeLabels[i]), btn -> {
                state.durationSeconds = val;
                if (customTimeField != null) customTimeField.setValue(String.valueOf(val));
            }).bounds(contentX + i * 64, top + 132, 60, 22).build());
        }
        customTimeField = new EditBox(font, contentX + 262, top + 132, 118, 22, Component.literal("Khác"));
        customTimeField.setValue(String.valueOf(state.durationSeconds));
        addRenderableWidget(customTimeField);

        long[] mins = {0L, 10_000L, 100_000L, 1_000_000L};
        String[] minLabels = {"Không", "10K", "100K", "1M"};
        for (int i = 0; i < mins.length; i++) {
            long val = mins[i];
            addRenderableWidget(Button.builder(Component.literal(minLabels[i]), btn -> {
                state.minBid = val;
                if (customMinBidField != null) customMinBidField.setValue(String.valueOf(val));
            }).bounds(contentX + i * 64, top + 184, 60, 22).build());
        }
        customMinBidField = new EditBox(font, contentX + 262, top + 184, 118, 22, Component.literal("Khác"));
        customMinBidField.setValue(String.valueOf(state.minBid));
        addRenderableWidget(customMinBidField);

        addRenderableWidget(Button.builder(
                Component.literal("Cộng dồn tiền: " + (state.stackTransfers ? "BẬT" : "TẮT")),
                btn -> {
                    state.stackTransfers = !state.stackTransfers;
                    rebuildWidgets();
                }).bounds(contentX + 262, top + 224, 118, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Bắt đầu"), btn -> {
            syncFieldsToState();
            String cmd = state.toServerCommand();
            if (minecraft != null) {
                KingAuctionMod.sendChatCommand(minecraft, cmd);
                state.statusText = "ĐANG MỞ";
                state.history.add(0, state.itemDisplayName + " x" + state.quantity + " | min " + state.minBid);
                KingAuctionMod.notifyLocal(minecraft, "Đã gửi lệnh: /" + cmd);
            }
        }).bounds(contentX, top + PANEL_H - 42, 184, 28).build());

        addRenderableWidget(Button.builder(Component.literal("Hủy bỏ"), btn -> {
            state.statusText = "ĐÃ HỦY";
            state.durationSeconds = 60;
            state.minBid = 0L;
            rebuildWidgets();
        }).bounds(contentX + 196, top + PANEL_H - 42, 184, 28).build());
    }

    private void syncFieldsToState() {
        if (itemIdField != null && !itemIdField.getValue().isBlank()) {
            state.itemId = itemIdField.getValue().trim();
        }
        if (qtyField != null) {
            try {
                state.quantity = Math.max(1, Integer.parseInt(qtyField.getValue().trim()));
            } catch (NumberFormatException ignored) {}
        }
        if (customTimeField != null) {
            try {
                state.durationSeconds = Math.max(5, Integer.parseInt(customTimeField.getValue().trim()));
            } catch (NumberFormatException ignored) {}
        }
        if (customMinBidField != null) {
            try {
                state.minBid = Math.max(0L, Long.parseLong(customMinBidField.getValue().trim()));
            } catch (NumberFormatException ignored) {}
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF0101626);
        graphics.renderOutline(left, top, PANEL_W, PANEL_H, 0xFF2B6CB0);
        graphics.fill(left + 136, top + 8, left + 138, top + PANEL_H - 8, 0xFF1E3A5F);

        graphics.drawString(font, "Cài đặt đấu giá", left + 16, top + 14, 0xE2E8F0, true);
        graphics.drawString(font, "◆ " + state.statusText, left + PANEL_W - 110, top + 14, 0x90CDF4, false);

        if (state.activeTab == AuctionConfigState.Tab.SESSION) {
            int contentX = left + 146;
            graphics.fill(contentX, top + 34, left + PANEL_W - 14, top + 114, 0x99162038);
            graphics.renderOutline(contentX, top + 34, (left + PANEL_W - 14) - contentX, 80, 0xFF3182CE);

            ResourceLocation id = ResourceLocation.tryParse(state.itemId);
            Item item = id != null ? BuiltInRegistries.ITEM.getOptional(id).orElse(Items.ELYTRA) : Items.ELYTRA;
            ItemStack preview = new ItemStack(item, Math.max(1, state.quantity));
            graphics.renderItem(preview, contentX + 18, top + 58);

            graphics.drawString(font, preview.getHoverName().getString(), contentX + 74, top + 42, 0xD6BCFA, true);
            graphics.drawString(font, "Thời gian", contentX, top + 120, 0xCBD5E0, false);
            graphics.drawString(font, "Giá tối thiểu", contentX, top + 172, 0xCBD5E0, false);
            graphics.drawString(font, "Cộng dồn tiền nhiều lần chuyển", contentX, top + 220, 0xFFFFFF, true);
            graphics.drawString(font, "Người chơi chuyển tiền cho bạn để đặt giá.", contentX, top + 236, 0xA0AEC0, false);
        } else if (state.activeTab == AuctionConfigState.Tab.HISTORY) {
            int x = left + 152;
            int y = top + 54;
            graphics.drawString(font, "Lịch sử phiên đấu giá", x, y - 16, 0xE2E8F0, true);
            List<String> items = state.history.isEmpty() ? List.of("Chưa có phiên nào được tạo.") : state.history;
            for (int i = 0; i < Math.min(8, items.size()); i++) {
                graphics.drawString(font, "• " + items.get(i), x, y + i * 16, 0xCBD5E0, false);
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
