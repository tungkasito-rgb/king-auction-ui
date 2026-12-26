package vn.kingmc.auctionui;

import java.util.ArrayList;
import java.util.List;

public class AuctionConfigState {
    public enum Tab {
        SESSION("Phiên"),
        EFFECTS("Hiệu ứng"),
        AUDIO("Âm thanh"),
        INTERFACE("Giao diện"),
        HISTORY("Lịch sử");

        public final String label;
        Tab(String label) { this.label = label; }
    }

    public Tab activeTab = Tab.SESSION;
    public String itemId = "minecraft:elytra";
    public String itemDisplayName = "Elytra";
    public String rarityTag = "SỬ THI";
    public int quantity = 1;

    public int durationSeconds = 60;
    public long minBid = 0L;
    public boolean stackTransfers = true;

    public boolean fireworkEffect = true;
    public boolean bossbarAnnounce = true;
    public float soundVolume = 1.0f;
    public boolean compactTooltip = true;
    public String statusText = "CHỜ PHIÊN";

    public final List<String> history = new ArrayList<>();

    public String toServerCommand() {
        return String.format(
                "ah create %s %d %d %d %s",
                itemId,
                quantity,
                durationSeconds,
                minBid,
                stackTransfers ? "stack" : "single"
        );
    }
}
