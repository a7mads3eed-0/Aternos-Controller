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
    private static final int MUTED = 0xFFB8C7D9;
    private TextFieldWidget addressField;
    private String notice = "Add a server address, then use Ping to check it.";
    private long noticeUntil;

    public AternosControllerScreen() { super(Text.literal("Aternos Controller")); }

    @Override protected void init() {
        int center = width / 2;
        addressField = new TextFieldWidget(textRenderer, center - 145, 62, 290, 22, Text.literal("Server address"));
        addressField.setMaxLength(255);
        addressField.setPlaceholder(Text.literal("example.aternos.me or host:port"));
        addDrawableChild(addressField);
        addDrawableChild(ButtonWidget.builder(Text.literal("Add server"), button -> {
            String address = addressField.getText().trim();
            if (AternosServerStore.add(address)) {
                addressField.setText("");
                notice = "Server address saved.";
            } else {
                notice = "Invalid or duplicate address.";
            }
            noticeUntil = System.currentTimeMillis() + 2500;
        }).dimensions(center - 145, 91, 140, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Open Aternos"),
                button -> Util.getOperatingSystem().open("https://aternos.org/servers/"))
                .dimensions(center + 5, 91, 140, 22).build());

        List<String> servers = AternosServerStore.all();
        int y = 128;
        for (String address : servers) {
            if (y > height - 130) break;
            final String current = address;
            addDrawableChild(ButtonWidget.builder(Text.literal("Ping"),
                    button -> { AternosServerPinger.refresh(current); notice = "Checking " + current; noticeUntil = System.currentTimeMillis() + 2500; })
                    .dimensions(center - 145, y, 48, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Copy"),
                    button -> { client.keyboard.setClipboard(current); notice = "Copied " + current; noticeUntil = System.currentTimeMillis() + 2500; })
                    .dimensions(center - 93, y, 48, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Remove"), button -> {
                AternosServerStore.remove(current);
                clearAndInit();
            }).dimensions(center - 41, y, 65, 20).build());
            y += 46;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Check all"), button -> {
            for (String address : AternosServerStore.all()) AternosServerPinger.refresh(address);
            notice = "Checking saved servers...";
            noticeUntil = System.currentTimeMillis() + 2500;
        }).dimensions(center - 145, height - 54, 90, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center + 55, height - 54, 90, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(0, 0, width, height, 0xE6101724);
        context.drawCenteredTextWithShadow(textRenderer, "A T E R N O S   C O N T R O L L E R", width / 2, 18, BLUE);
        context.drawCenteredTextWithShadow(textRenderer, "Saved servers  •  " + AternosServerStore.all().size(),
                width / 2, 38, MUTED);
        if (AternosServerStore.all().isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, "Add your first server address above", width / 2, 137, MUTED);
        } else {
            int y = 132;
            for (String address : AternosServerStore.all()) {
                String summary = AternosServerPinger.get(address).summary();
                context.drawTextWithShadow(textRenderer, address, width / 2 - 145, y + 22, 0xFFFFFFFF);
                int color = AternosServerPinger.get(address).online() ? 0xFF70D69A : MUTED;
                context.drawTextWithShadow(textRenderer, summary, width / 2 - 145, y + 34, color);
                y += 46;
                if (y > height - 65) break;
            }
        }
        if (System.currentTimeMillis() < noticeUntil)
            context.drawCenteredTextWithShadow(textRenderer, notice, width / 2, height - 72, MUTED);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public void close() { if (client != null) client.setScreen(null); }
    @Override public boolean shouldPause() { return false; }
}
