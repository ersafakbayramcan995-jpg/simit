package com.simitclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Deque;

public class SimitClient implements ClientModInitializer {
    public static final String MOD_ID = "simitclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping openMenuKey;
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean leftWasDown;
    private static boolean rightWasDown;

    private static boolean lastFullbright;
    private static Double savedGamma;
    private static boolean lastZoom;
    private static Integer savedFov;

    @Override
    public void onInitializeClient() {
        SimitSettings.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.simitclient.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                client.setScreen(new SimitMenuScreen());
            }

            updateClickCounters(client);
            applyVisualOptions(client);
            SimitAutoMiner.tick(client);
        });

        SimitHud.register();
        LOGGER.info("Simit Client 1.21.11 başlatıldı.");
    }

    private static void updateClickCounters(Minecraft client) {
        if (client.getWindow() == null) return;

        long now = System.currentTimeMillis();
        boolean leftDown = false;
        boolean rightDown = false;

        if (client.screen == null) {
            long handle = client.getWindow().getWindow();
            leftDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
            rightDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS;
        }

        if (leftDown && !leftWasDown) LEFT_CLICKS.addLast(now);
        if (rightDown && !rightWasDown) RIGHT_CLICKS.addLast(now);
        leftWasDown = leftDown;
        rightWasDown = rightDown;

        trimClicks(LEFT_CLICKS, now);
        trimClicks(RIGHT_CLICKS, now);
    }

    private static void trimClicks(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) {
            clicks.removeFirst();
        }
    }

    public static int getLeftCps() {
        return LEFT_CLICKS.size();
    }

    public static int getRightCps() {
        return RIGHT_CLICKS.size();
    }

    private static void applyVisualOptions(Minecraft client) {
        if (client.options == null) return;

        boolean fullbright = SimitSettings.isEnabled(SimitModule.FULLBRIGHT);
        if (fullbright != lastFullbright) {
            if (fullbright) {
                savedGamma = client.options.gamma().get();
                client.options.gamma().set(10.0);
            } else if (savedGamma != null) {
                client.options.gamma().set(savedGamma);
                savedGamma = null;
            }
            lastFullbright = fullbright;
        }

        boolean zoom = SimitSettings.isEnabled(SimitModule.ZOOM);
        if (zoom != lastZoom) {
            if (zoom) {
                savedFov = client.options.fov().get();
                client.options.fov().set(30);
            } else if (savedFov != null) {
                client.options.fov().set(savedFov);
                savedFov = null;
            }
            lastZoom = zoom;
        }
    }
}
