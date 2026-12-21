package dev.headsup;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumMap;
import java.util.Map;

/** Mixin・キー登録・HUD描画を使わず、クライアントのtickイベントだけで動く。 */
public final class HeadsUpClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("HeadsUp Alerts");
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    /** スロットごとの警告済みアイテム。同じ物を持っている間は再警告しない。 */
    private final Map<EquipmentSlot, Item> warned = new EnumMap<>(EquipmentSlot.class);
    private static Config config;
    private boolean wasDead;
    private boolean openSettings;

    static Config config() {
        return config;
    }

    @Override
    public void onInitializeClient() {
        config = Config.load();
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        // チャット画面が閉じた後で開くため、次のtickまで遅らせる
        Platform.registerCommand("headsup", () -> openSettings = true);
        LOGGER.info("HeadsUp Alerts loaded");
    }

    private void onTick(Minecraft client) {
        if (openSettings) {
            openSettings = false;
            Platform.setScreen(client, new SettingsScreen(null, config));
        }

        LocalPlayer player = client.player;
        if (player == null) {
            warned.clear();
            wasDead = false;
            return;
        }

        boolean dead = player.isDeadOrDying();
        if (dead && !wasDead && config.deathLocation && client.level != null) {
            reportDeath(player, client.level);
        }
        wasDead = dead;

        if (!dead && config.durabilityWarning && !player.isSpectator()) {
            checkDurability(player);
        }
    }

    private void checkDurability(LocalPlayer player) {
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isDamageableItem() || !isLow(stack.getDamageValue(), stack.getMaxDamage())) {
                warned.remove(slot);
                continue;
            }
            if (warned.put(slot, stack.getItem()) == stack.getItem()) {
                continue;
            }
            int left = stack.getMaxDamage() - stack.getDamageValue();
            Platform.overlay(player, Component.translatable(
                    "headsup_alerts.durability", stack.getHoverName(), left));
            if (config.sound) {
                player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 0.5F);
            }
            LOGGER.info("Low durability: {} ({} left)", stack.getItem(), left);
        }
    }

    private boolean isLow(int damage, int maxDamage) {
        int threshold = Math.max(1, maxDamage * config.thresholdPercent / 100);
        return maxDamage - damage <= threshold;
    }

    private void reportDeath(LocalPlayer player, ClientLevel level) {
        BlockPos pos = player.blockPosition();
        Component dimension = dimensionName(level.dimension());
        Platform.chat(player, Component.translatable(
                "headsup_alerts.death", pos.getX(), pos.getY(), pos.getZ(), dimension));
        LOGGER.info("Died at {} {} {} in {}", pos.getX(), pos.getY(), pos.getZ(), level.dimension());
    }

    private static Component dimensionName(ResourceKey<Level> key) {
        if (key == Level.OVERWORLD) return Component.translatable("headsup_alerts.dimension.overworld");
        if (key == Level.NETHER) return Component.translatable("headsup_alerts.dimension.nether");
        if (key == Level.END) return Component.translatable("headsup_alerts.dimension.end");
        // ResourceKeyのIDを取り出すメソッドは版によって名前が違うため、文字列表現から取り出す
        String text = key.toString();
        return Component.literal(text.substring(text.lastIndexOf(' ') + 1).replace("]", ""));
    }
}
