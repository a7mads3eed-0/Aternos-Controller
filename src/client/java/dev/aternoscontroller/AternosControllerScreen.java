package dev.aternoscontroller;

import java.awt.Desktop;
import java.net.URI;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class AternosControllerScreen extends Screen {
    private static final int BLUE = 0xFF39A9FF;
    private static final int MUTED = 0xFFB8C7D9;
    private EditBox addressField;
    private String notice = "Add a server address, then use Ping to check it.";
    private long noticeUntil;

    public AternosControllerScreen() {
        super(Component.literal("Aternos Controller"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        addressField = new EditBox(font, center - 145, 62, 290, 22, Component.literal("Server address"));
        addressField.setMaxLength(255);
        addressField.setHint(Component.literal("example.aternos.me or host:port"));
        addRenderableWidget(addressField);

        addRenderableWidget(Button.builder(Component.literal("Add server"), button -> {
            String address = addressField.getValue().trim();
            if (AternosServerStore.add(address)) {
                addressField.setValue("");
                notice = "Server address saved.";
            } else {
                notice = "Invalid or duplicate address.";
            }
            noticeUntil = System.currentTimeMillis() + 2500;
        }).bounds(center - 145, 91, 140, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Open Aternos"),
                button -> {
                    try {
                        if (Desktop.isDesktopSupported()) {
                            Desktop.getDesktop().browse(URI.create("https://aternos.org/servers/"));
                        } else {
                            notice = "Open https://aternos.org/servers/ in your browser.";
                            noticeUntil = System.currentTimeMillis() + 4000;
                        }
                    } catch (Exception exception) {
                        notice = "Could not open browser. Visit aternos.org/servers/";
                        noticeUntil = System.currentTimeMillis() + 4000;
                    }
                })
                .bounds(center + 5, 91, 140, 20).build());

        List<String> servers = AternosServerStore.all();
        int y = 128;
        for (String address : servers) {
            if (y > height - 130) break;
            final String current = address;
            addRenderableWidget(Button.builder(Component.literal("Ping"),
                    button -> {
                        AternosServerPinger.refresh(current);
                        notice = "Checking " + current;
                        noticeUntil = System.currentTimeMillis() + 2500;
                    }).bounds(center - 145, y, 48, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Copy"),
                    button -> {
                        minecraft.keyboardHandler.setClipboard(current);
                        notice = "Copied " + current;
                        noticeUntil = System.currentTimeMillis() + 2500;
                    }).bounds(center - 93, y, 48, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Remove"), button -> {
                AternosServerStore.remove(current);
                rebuildWidgets();
            }).bounds(center - 41, y, 65, 20).build());
            y += 46;
        }

        addRenderableWidget(Button.builder(Component.literal("Check all"), button -> {
            for (String address : AternosServerStore.all()) AternosServerPinger.refresh(address);
            notice = "Checking saved servers...";
            noticeUntil = System.currentTimeMillis() + 2500;
        }).bounds(center - 145, height - 54, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(center + 55, height - 54, 90, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0xE6101724);
        graphics.centeredText(font, "A T E R N O S   C O N T R O L L E R", width / 2, 18, BLUE);
        graphics.centeredText(font, "Saved servers  •  " + AternosServerStore.all().size(),
                width / 2, 38, MUTED);

        if (AternosServerStore.all().isEmpty()) {
            graphics.centeredText(font, "Add your first server address above", width / 2, 137, MUTED);
        } else {
            int y = 132;
            for (String address : AternosServerStore.all()) {
                AternosServerPinger.Status status = AternosServerPinger.get(address);
                graphics.text(font, address, width / 2 - 145, y + 22, 0xFFFFFFFF);
                int color = status.online() ? 0xFF70D69A : MUTED;
                graphics.text(font, status.summary(), width / 2 - 145, y + 34, color);
                y += 46;
                if (y > height - 65) break;
            }
        }

        if (System.currentTimeMillis() < noticeUntil) {
            graphics.centeredText(font, notice, width / 2, height - 72, MUTED);
        }
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        if (minecraft != null && minecraft.gui.screen() == this) {
            minecraft.gui.setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
