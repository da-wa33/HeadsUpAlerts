package dev.headsup.test;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.util.Properties;

/** 壊れかけのツルハシを持たせてから死亡させる。結果はログとスクリーンショットで確認する。 */
@SuppressWarnings("UnstableApiUsage")
public final class HeadsUpGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.waitTicks(40);
            world.getServer().runCommand("gamemode survival @a");
            world.getServer().runCommand(
                    "item replace entity @a weapon.mainhand with minecraft:diamond_pickaxe[damage=1550]");
            context.waitTicks(20);
            context.takeScreenshot("durability");
            world.getServer().runCommand("kill @a");
            context.waitTicks(30);
            context.takeScreenshot("death");
            context.runOnClient(client -> client.player.respawn());
            context.waitTicks(40);
            testSettingsScreen(context);
        }
    }

    /** コマンドで設定画面を開き、マウスで操作して、保存された内容を確かめる。 */
    private void testSettingsScreen(ClientGameTestContext context) {
        openByCommand(context);
        context.takeScreenshot("settings");

        click(context, 3, 0.5); // 警告音を切る
        click(context, 2, 0.75); // スライダーを3/4の位置に
        context.takeScreenshot("settings_changed");
        click(context, 6, 0.5); // 完了
        check(context.computeOnClient(client -> currentScreen(client) == null), "screen did not close");
        Properties saved = readConfig();
        check("false".equals(saved.getProperty("sound")), "sound not saved: " + saved);
        check(Integer.parseInt(saved.getProperty("thresholdPercent")) > 30, "threshold not saved: " + saved);

        openByCommand(context);
        click(context, 5, 0.5); // 初期設定に戻す
        click(context, 6, 0.5);
        saved = readConfig();
        check("true".equals(saved.getProperty("sound")) && "10".equals(saved.getProperty("thresholdPercent")),
                "reset not saved: " + saved);

        if (FabricLoader.getInstance().isModLoaded("modmenu")) {
            testModMenu(context);
        }

        context.runOnClient(client -> {
            client.getLanguageManager().setSelected("ja_jp");
            client.reloadResourcePacks();
        });
        context.waitTicks(100);
        openByCommand(context);
        context.takeScreenshot("settings_ja");
        click(context, 6, 0.5);
    }

    private void testModMenu(ClientGameTestContext context) {
        context.runOnClient(client -> {
            try {
                Object api = FabricLoader.getInstance().getEntrypointContainers("modmenu", Object.class).stream()
                        .filter(c -> c.getProvider().getMetadata().getId().equals("headsup_alerts"))
                        .findFirst().orElseThrow().getEntrypoint();
                Object factory = Class.forName("com.terraformersmc.modmenu.api.ModMenuApi")
                        .getMethod("getModConfigScreenFactory").invoke(api);
                Object screen = Class.forName("com.terraformersmc.modmenu.api.ConfigScreenFactory")
                        .getMethod("create", Screen.class).invoke(factory, (Object) null);
                check(screen instanceof Screen, "Mod Menu factory returned " + screen);
                LoggerFactory.getLogger("HeadsUp Test").info("Mod Menu factory OK");
            } catch (ReflectiveOperationException e) {
                throw new AssertionError(e);
            }
        });
    }

    private static void openByCommand(ClientGameTestContext context) {
        context.runOnClient(client -> client.player.connection.sendCommand("headsup"));
        context.waitTicks(10);
        check(context.computeOnClient(client -> currentScreen(client) != null), "screen did not open");
    }

    /** index番目のウィジェットの、左端から fraction の位置をクリックする。 */
    private static void click(ClientGameTestContext context, int index, double fraction) {
        double[] pos = context.computeOnClient(client -> {
            AbstractWidget widget = (AbstractWidget) currentScreen(client).children().get(index);
            double scale = client.getWindow().getGuiScale();
            return new double[]{(widget.getX() + widget.getWidth() * fraction) * scale,
                    (widget.getY() + widget.getHeight() / 2.0) * scale};
        });
        context.getInput().setCursorPos(pos[0], pos[1]);
        context.getInput().pressMouse(leftMouseButton());
        context.waitTicks(5);
    }

    /** 左クリックの番号は版で違うため、実行中のゲームの定数を読む。 */
    private static int leftMouseButton() {
        try {
            return InputConstants.class.getField("MOUSE_BUTTON_LEFT").getInt(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    /** 26.2以降は画面が Minecraft から Gui に移ったので、名前で取り出す。 */
    private static Screen currentScreen(Minecraft client) {
        try {
            try {
                return (Screen) Minecraft.class.getField("screen").get(client);
            } catch (NoSuchFieldException e) {
                return (Screen) client.gui.getClass().getMethod("screen").invoke(client.gui);
            }
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static Properties readConfig() {
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(
                FabricLoader.getInstance().getConfigDir().resolve("headsup_alerts.properties"))) {
            p.load(in);
        } catch (IOException e) {
            throw new AssertionError(e);
        }
        return p;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
