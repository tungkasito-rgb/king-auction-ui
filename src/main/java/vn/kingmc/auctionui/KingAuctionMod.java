package vn.kingmc.auctionui;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class KingAuctionMod implements ClientModInitializer {
    public static final String MOD_ID = "kingauctionui";
    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.kingauctionui.open",
                GLFW.GLFW_KEY_G,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (openGuiKey.consumeClick()) {
                client.setScreen(new AuctionSetupScreen());
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("kingah")
                        .executes(ctx -> {
                            Minecraft client = ctx.getSource().getClient();
                            client.execute(() -> client.setScreen(new AuctionSetupScreen()));
                            return 1;
                        })
                        .then(ClientCommandManager.argument("preset", StringArgumentType.word())
                                .executes(ctx -> {
                                    String preset = StringArgumentType.getString(ctx, "preset");
                                    Minecraft client = ctx.getSource().getClient();
                                    client.execute(() -> {
                                        AuctionSetupScreen screen = new AuctionSetupScreen();
                                        screen.applyPreset(preset);
                                        client.setScreen(screen);
                                    });
                                    return 1;
                                }))));
    }

    public static void sendChatCommand(Minecraft client, String command) {
        if (client.player == null || client.getConnection() == null) return;
        String normalized = command.startsWith("/") ? command.substring(1) : command;
        client.getConnection().sendCommand(normalized);
    }

    public static void notifyLocal(Minecraft client, String message) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal("§6[KingMC Auction] §f" + message), false);
        }
    }
}
