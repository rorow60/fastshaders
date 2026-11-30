package com.fastshaders;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class FastShadersScreen extends Screen {
    private TextFieldWidget field;
    private ButtonWidget toggle, drop;

    public FastShadersScreen() { super(Text.literal("FastShaders")); }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        field = new TextFieldWidget(textRenderer, x, 50, 200, 20, Text.literal("Shader pack"));
        field.setMaxLength(128);
        field.setPlaceholder(Text.literal("Nom du shader (ex: Photon.zip)"));
        field.setText(FastShadersClient.pack);
        field.setChangedListener(s -> FastShadersClient.pack = s.trim());
        addDrawableChild(field);

        toggle = addDrawableChild(ButtonWidget.builder(label(), b -> {
            FastShadersClient.setShaders(!FastShadersClient.isOn());
            b.setMessage(label());
        }).dimensions(x, 80, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> change(-1)).dimensions(x, 110, 20, 20).build());
        drop = addDrawableChild(ButtonWidget.builder(dropLabel(), b -> {}).dimensions(x + 22, 110, 156, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> change(1)).dimensions(x + 180, 110, 20, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Tester et activer (auto)"),
            b -> FastShadersClient.startTest()).dimensions(x, 140, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Fermer"), b -> close()).dimensions(x, 170, 200, 20).build());
    }

    private Text label() { return Text.literal("Shaders : " + (FastShadersClient.isOn() ? "ON" : "OFF")); }
    private Text dropLabel() { return Text.literal("Chute max : " + FastShadersClient.maxDrop + " FPS"); }
    private void change(int d) {
        FastShadersClient.maxDrop = Math.max(0, Math.min(60, FastShadersClient.maxDrop + d));
        drop.setMessage(dropLabel());
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 25, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(FastShadersClient.status), width / 2, 200, 0xAAAAAA);
    }
}
