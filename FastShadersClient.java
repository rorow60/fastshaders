package com.fastshaders;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class FastShadersClient implements ClientModInitializer {
    public static int maxDrop = 5;          // chute de FPS max autorisée
    public static String pack = "";         // nom du shader pack (ex: "ComplementaryReimagined.zip")
    public static String status = "Prêt";
    private static KeyBinding key;
    // 0 repos, 1 attente OFF, 2 mesure OFF, 3 attente ON, 4 mesure ON
    private static int phase = 0, ticks = 0, sum = 0, baseline = 0;

    @Override
    public void onInitializeClient() {
        key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.fastshaders.open", GLFW.GLFW_KEY_K, "category.fastshaders"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) mc.setScreen(new FastShadersScreen());
            guardTick(mc);
        });
    }

    public static boolean isOn() { return IrisApi.getInstance().getConfig().areShadersEnabled(); }

    public static void setShaders(boolean on) {
        try {
            if (on && !pack.isEmpty()) {
                Iris.getIrisConfig().setShaderPackName(pack);
                Iris.getIrisConfig().save();
            }
            IrisApi.getInstance().getConfig().setShadersEnabledAndApply(on);
        } catch (Exception e) { status = "Erreur : " + e.getMessage(); }
    }

    public static void startTest() {
        setShaders(false);
        phase = 1; ticks = 0; sum = 0;
        status = "Mesure sans shader...";
    }

    private static void guardTick(MinecraftClient mc) {
        if (phase == 0) return;
        ticks++;
        int fps = mc.getCurrentFps();
        switch (phase) {
            case 1 -> { if (ticks > 100) { phase = 2; ticks = 0; sum = 0; } }
            case 2 -> { sum += fps;
                if (ticks >= 100) { baseline = sum / ticks; setShaders(true);
                    phase = 3; ticks = 0; status = "Mesure avec shader..."; } }
            case 3 -> { if (ticks > 200) { phase = 4; ticks = 0; sum = 0; } }
            case 4 -> { sum += fps;
                if (ticks >= 100) {
                    int with = sum / ticks, drop = baseline - with;
                    if (drop > maxDrop) { setShaders(false);
                        status = "Désactivé : -" + drop + " FPS (" + baseline + " -> " + with + ")";
                    } else status = "OK : -" + Math.max(drop, 0) + " FPS (" + baseline + " -> " + with + ")";
                    phase = 0;
                } }
        }
    }
}
