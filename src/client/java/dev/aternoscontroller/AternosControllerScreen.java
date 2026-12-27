package dev.aternoscontroller;

import java.awt.Desktop;
import java.net.URI;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AternosControllerScreen extends Screen {
    private static final int BLUE = 0xFF39A9FF;
    private static final int MUTED = 0xFFB8C7D9;
    private static final int ROW_HEIGHT = 46;
    private EditBox addressField;
    private String notice = "Add a server address, then use Ping to check it.";
    private long noticeUntil;
    private int firstVisibleServer;

    public AternosControllerScreen() {
        super(Component.literal("Aternos Controller"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        addressField = new EditBox(font, center - 185, 62, 370, 22, Component.literal("Server address"));
        addressField.setMaxLength(255);
        addressField.setHint(Component.literal("example.aternos.me or host:port"));
        addRenderableWidget(addressField);

        addRenderableWidget(Button.builder(Component.literal("Add server"), button -> {
            String address = addressField.getValue().trim();
            if (AternosServerStore.add(address)) {
                addressField.setValue("");
                notice = "Server address saved.";
                firstVisibleServer = Math.max(0, AternosServerStore.all().size() - visibleServerCount());
            } else {
                notice = "Invalid or duplicate address.";
            }
            noticeUntil = System.currentTimeMillis() + 2500;
            rebuildWidgets();
        }).bounds(center - 185, 91, 180, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Open Aternos dashboard"),
                button -> openDashboard()).bounds(center + 5, 91, 180, 20).build());

        List<String> servers = AternosServerStore.all();
        int maxFirst = Math.max(0, servers.size() - visibleServerCount());
        firstVisibleServer = Math.min(firstVisibleServer, maxFirst);
        int y = 128;
        for (String address : servers.subList(firstVisibleServer,
                Math.min(servers.size(), firstVisibleServer + visibleServerCount()))) {
            final String current = address;
            addRenderableWidget(Button.builder(Component.literal("Ping"),
                    button -> {
                        AternosServerPinger.refresh(current);
                        notice = "Checking " + current;
                        noticeUntil = System.currentTimeMillis() + 2500;
                    }).bounds(center - 185, y, 43, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Copy"),
                    button -> {
                        minecraft.keyboardHandler.setClipboard(current);
                        notice = "Copied " + current;
                        noticeUntil = System.currentTimeMillis() + 2500;
                    }).bounds(center - 138, y, 43, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Manage"),
                    button -> openDashboard()).bounds(center - 91, y, 72, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Remove"), button -> {
                AternosServerStore.remove(current);
                firstVisibleServer = Math.min(firstVisibleServer,
                        Math.max(0, AternosServerStore.all().size() - visibleServerCount()));
                rebuildWidgets();
            }).bounds(center - 15, y, 72, 20).build());
            y += ROW_HEIGHT;
        }

        addRenderableWidget(Button.builder(Component.literal("Check all"), button -> {
            for (String address : AternosServerStore.all()) AternosServerPinger.refresh(address);
            notice = "Checking saved servers...";
            noticeUntil = System.currentTimeMillis() + 2500;
        }).bounds(center - 185, height - 54, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(center + 95, height - 54, 90, 20).build());
    }

    private int visibleServerCount() {
        return Math.max(1, (height - 205) / ROW_HEIGHT);
    }

    private void openDashboard() {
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
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxFirst = Math.max(0, AternosServerStore.all().size() - visibleServerCount());
        int next = Math.max(0, Math.min(maxFirst, firstVisibleServer - (int) Math.signum(verticalAmount)));
        if (next != firstVisibleServer) {
            firstVisibleServer = next;
            rebuildWidgets();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0xE6101724);
        graphics.centeredText(font, "A T E R N O S   C O N T R O L L E R", width / 2, 18, BLUE);
        List<String> servers = AternosServerStore.all();
        graphics.centeredText(font, "Saved servers  •  " + servers.size(),
                width / 2, 38, MUTED);

        if (servers.isEmpty()) {
            graphics.centeredText(font, "Add your first server address above", width / 2, 137, MUTED);
        } else {
            int y = 132;
            for (String address : servers.subList(firstVisibleServer,
                    Math.min(servers.size(), firstVisibleServer + visibleServerCount()))) {
                AternosServerPinger.Status status = AternosServerPinger.get(address);
                graphics.text(font, address, width / 2 - 185, y + 22, 0xFFFFFFFF);
                int color = status.online() ? 0xFF70D69A : MUTED;
                graphics.text(font, status.summary(), width / 2 - 185, y + 34, color);
                y += ROW_HEIGHT;
            }
            if (servers.size() > visibleServerCount()) {
                graphics.centeredText(font,
                        "Scroll to view servers  •  " + (firstVisibleServer + 1) + "-"
                                + Math.min(servers.size(), firstVisibleServer + visibleServerCount())
                                + " of " + servers.size(),
                        width / 2, height - 72, MUTED);
            }
        }

        if (System.currentTimeMillis() < noticeUntil) {
            graphics.centeredText(font, notice, width / 2, height - 86, MUTED);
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
