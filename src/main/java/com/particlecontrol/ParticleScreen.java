package com.particlecontrol;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Locale;

public class ParticleScreen extends Screen {
    private static final int PER_PAGE = 7;

    private final Screen parent;
    private final List<String> ids;
    private int page = 0;

    public ParticleScreen(Screen parent) {
        super(Text.literal("Particle Control"));
        this.parent = parent;
        this.ids = Registries.PARTICLE_TYPE.getIds().stream().map(Identifier::toString).sorted().toList();
    }

    private int pageCount() {
        return Math.max(1, (ids.size() + PER_PAGE - 1) / PER_PAGE);
    }

    private static Text onOff(boolean on) {
        return Text.literal(on ? "ON" : "OFF").formatted(on ? Formatting.GREEN : Formatting.RED);
    }

    private Text masterText() {
        return Text.literal("All particles: ").append(onOff(PCConfig.get().allParticles));
    }

    private Text rowText(String id) {
        String name = id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
        String shown = this.textRenderer.trimToWidth(name, 105);
        return Text.literal(shown + " ").append(onOff(PCConfig.get().isEnabled(id)));
    }

    @Override
    protected void init() {
        PCConfig config = PCConfig.get();
        int cx = this.width / 2;

        this.addDrawableChild(ButtonWidget.builder(masterText(), button -> {
            config.allParticles = !config.allParticles;
            button.setMessage(masterText());
        }).dimensions(cx - 155, 28, 310, 20).build());

        int y = 54;
        int start = page * PER_PAGE;
        int end = Math.min(ids.size(), start + PER_PAGE);
        for (int i = start; i < end; i++) {
            final String id = ids.get(i);
            this.addDrawableChild(ButtonWidget.builder(rowText(id), button -> {
                config.setEnabled(id, !config.isEnabled(id));
                button.setMessage(rowText(id));
            }).dimensions(cx - 155, y, 150, 20).build());
            this.addDrawableChild(new SizeSlider(cx + 5, y, 150, 20, id));
            y += 24;
        }

        int bottom = this.height - 28;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("< Prev"), button -> {
            if (page > 0) {
                page--;
                this.clearAndInit();
            }
        }).dimensions(cx - 155, bottom, 70, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Next >"), button -> {
            if (page < pageCount() - 1) {
                page++;
                this.clearAndInit();
            }
        }).dimensions(cx - 80, bottom, 70, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset all"), button -> {
            config.resetAll();
            this.clearAndInit();
        }).dimensions(cx - 5, bottom, 70, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> this.close())
                .dimensions(cx + 70, bottom, 85, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 10, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Page " + (page + 1) + " / " + pageCount()), this.width / 2, this.height - 42, 0xFFAAAAAA);
    }

    @Override
    public void removed() {
        PCConfig.get().save();
    }

    @Override
    public void close() {
        PCConfig.get().save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    private static double toSlider(float scale) {
        return (scale - PCConfig.MIN_SCALE) / (PCConfig.MAX_SCALE - PCConfig.MIN_SCALE);
    }

    private static float fromSlider(double value) {
        double scale = PCConfig.MIN_SCALE + value * (PCConfig.MAX_SCALE - PCConfig.MIN_SCALE);
        return (float) (Math.round(scale * 20.0) / 20.0);
    }

    private static class SizeSlider extends SliderWidget {
        private final String id;

        SizeSlider(int x, int y, int width, int height, String id) {
            super(x, y, width, height, Text.empty(), toSlider(PCConfig.get().getScale(id)));
            this.id = id;
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Text.literal(String.format(Locale.ROOT, "Size: %.2fx", fromSlider(this.value))));
        }

        @Override
        protected void applyValue() {
            PCConfig.get().setScale(id, fromSlider(this.value));
        }
    }
}
