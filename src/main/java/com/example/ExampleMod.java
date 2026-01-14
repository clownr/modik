package net.example.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.glfw.GLFW;
import java.util.Random;

public class UltraKillauraMod implements ClientModInitializer {

    private static KeyBinding killauraKey;
    private static boolean isEnabled = false;
    private final Random random = new Random();

    // Настройки для теста
    private final double range = 4.0;
    private final int targetCPS = 12; // Желаемое количество кликов в секунду
    private int delayTimer = 0;

    @Override
    public void onInitializeClient() {
        killauraKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.testmod.ultra",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.testmod.combat"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            while (killauraKey.wasPressed()) {
                isEnabled = !isEnabled;
                client.player.sendMessage(new LiteralText("§6[Audit] §fMode: " + (isEnabled ? "§aSTRESS TEST" : "§cOFF")), true);
            }

            if (isEnabled) {
                if (delayTimer > 0) {
                    delayTimer--;
                    return;
                }

                Entity target = findTarget(client);
                if (target != null && client.player.canSee(target)) {
                    
                    // 1. Логика Critical Hits (Пакетные криты)
                    // Имитируем небольшой подскок перед ударом для сервера
                    if (client.player.isOnGround()) {
                        sendCritPackets(client);
                    }

                    // 2. Атака
                    client.interactionManager.attackEntity(client.player, target);
                    client.player.swingHand(Hand.MAIN_HAND);

                    // 3. Расчет средней задержки для CPS
                    // В Minecraft 20 тиков в сек. Если цель 12 CPS, задержка ~1.6 тика.
                    // Используем рандом для имитации среднего значения.
                    delayTimer = (20 / targetCPS) + (random.nextBoolean() ? 0 : 1);
                }
            }
        });
    }

    private void sendCritPackets(MinecraftClient client) {
        // Отправка пакетов микродвижения вверх-вниз для обмана проверки на криты
        double x = client.player.getX();
        double y = client.player.getY();
        double z = client.player.getZ();

        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionOnly(x, y + 0.0625, z, false));
        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionOnly(x, y, z, false));
        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionOnly(x, y + 1.1E-5, z, false));
        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionOnly(x, y, z, false));
    }

    private Entity findTarget(MinecraftClient mc) {
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity && entity != mc.player && entity.isAlive()) {
                if (mc.player.distanceTo(entity) <= range) return entity;
            }
        }
        return null;
    }
}
