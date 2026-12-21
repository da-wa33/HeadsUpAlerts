package dev.headsup;

import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Method;

/** Minecraftの版によって名前が違う呼び出し。 */
final class Platform {
    static void overlay(LocalPlayer player, Component message) {
        player.sendOverlayMessage(message);
    }

    static void chat(LocalPlayer player, Component message) {
        player.sendSystemMessage(message);
    }

    /** 26.2で Minecraft#setScreen が Gui#setScreen に移った。26.xは難読化がないので名前で探せる。 */
    static void setScreen(Minecraft client, Screen screen) {
        try {
            Object target = client;
            Method method;
            try {
                method = Minecraft.class.getMethod("setScreen", Screen.class);
            } catch (NoSuchMethodException e) {
                target = client.gui;
                method = client.gui.getClass().getMethod("setScreen", Screen.class);
            }
            method.invoke(target, screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not open the settings screen", e);
        }
    }

    static void registerCommand(String name, Runnable action) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
                dispatcher.register(ClientCommands.literal(name).executes(context -> {
                    action.run();
                    return 1;
                })));
    }
}
