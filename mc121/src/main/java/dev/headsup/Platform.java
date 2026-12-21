package dev.headsup;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/** Minecraftの版によって名前が違う呼び出し。 */
final class Platform {
    static void overlay(LocalPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    static void chat(LocalPlayer player, Component message) {
        player.displayClientMessage(message, false);
    }

    static void setScreen(Minecraft client, Screen screen) {
        client.setScreen(screen);
    }

    static void registerCommand(String name, Runnable action) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
                dispatcher.register(ClientCommandManager.literal(name).executes(context -> {
                    action.run();
                    return 1;
                })));
    }
}
