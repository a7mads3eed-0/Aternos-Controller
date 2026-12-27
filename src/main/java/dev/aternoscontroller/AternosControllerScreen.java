package dev.aternoscontroller;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.util.List;

public final class AternosControllerScreen extends Screen {
    private static final int BLUE = 0xFF39A9FF;
    private TextFieldWidget addressField;
    private String selectedAddress;
    public AternosControllerScreen() { super(Text.literal("Aternos Controller")); }

    @Override protected void init() {
        int center = width / 2;
        addressField = new TextFieldWidget(textRenderer, center - 145, 62, 290, 22, Text.literal("Server address"));
        addressField.setMaxLength(255);
        addressField.setPlaceholder(Text.literal("example.aternos.me"));
        addDrawableChild(addressField);
        addDrawableChild(ButtonWidget.builder(Text.literal("Add server"), button -> {
            if (AternosServerStore.add(addressField.getText())) {
                selectedAddress = addressField.getText().trim();
                addressField.setText("");
                clearAndInit();
            }
        }).dimensions(center - 145, 91, 140, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Open Aternos"),
                button -> Util.getOperatingSystem().open("https://aternos.org/servers/"))
                .dimensions(center + 5, 91, 140, 22).build());
        List<String> servers = AternosServerStore.all();
        int y = 126;
        for (String address : servers) {
            final String current = address;
            addDrawableChild(ButtonWidget.builder(Text.literal((address.equals(selectedAddress) ? "✓ " : "") + address),
                    button -> { selectedAddress = current; clearAndInit(); })
                    .dimensions(center - 145, y, 190, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Copy"), button -> {
                client.keyboard.setClipboard(current); selectedAddress = current;
            }).dimensions(center + 50, y, 65, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Remove"), button -> {
                AternosServerStore.remove(current);
                if (current.equals(selectedAddress)) selectedAddress = null;
                clearAndInit();
            }).dimensions(center + 120, y, 75, 20).build());
            y += 25;
            if (y > height - 55) break;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 50, height - 32, 100, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(0, 0, width, height, 0xE6101724);
        context.drawCenteredTextWithShadow(textRenderer, "A T E R N O S   C O N T R O L L E R", width / 2, 20, BLUE);
        context.drawCenteredTextWithShadow(textRenderer, "Manage your saved server addresses", width / 2, 39, 0xFFB8C7D9);
        if (AternosServerStore.all().isEmpty())
            context.drawCenteredTextWithShadow(textRenderer, "Add your first server address above", width / 2, 132, 0xFFB8C7D9);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public void close() { if (client != null) client.setScreen(null); }
    @Override public boolean shouldPause() { return false; }
}