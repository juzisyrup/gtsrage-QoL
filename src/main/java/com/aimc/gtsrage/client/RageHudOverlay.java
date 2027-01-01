package com.aimc.gtsrage.client;

import com.aimc.gtsrage.config.RageConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class RageHudOverlay implements IGuiOverlay {
    public static final RageHudOverlay INSTANCE = new RageHudOverlay();

    private static final int BOX_WIDTH = 136;
    private static final int BOX_HEIGHT = 28;
    private static final int BAR_HEIGHT = 7;

    private RageHudOverlay() {
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        if (!RageConfig.HUD_ENABLED.get()) return;
        if (!RageHudData.hasTarget()) return;

        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || mc.f_91066_.f_92062_) return;

        Font font = mc.f_91062_;
        double rage = RageHudData.rage();
        double maxRage = RageHudData.maxRage();
        double ratio = Math.max(0.0, Math.min(1.0, rage / maxRage));

        int offsetX = RageConfig.HUD_OFFSET_X.get();
        int offsetY = RageConfig.HUD_OFFSET_Y.get();
        int x = screenWidth - BOX_WIDTH - offsetX;
        int y = screenHeight - BOX_HEIGHT - offsetY;

        // Translucent dark card + subtle border
        graphics.m_280509_(x, y, x + BOX_WIDTH, y + BOX_HEIGHT, 0x99101014);
        graphics.m_280509_(x, y, x + BOX_WIDTH, y + 1, 0x66FFFFFF);
        graphics.m_280509_(x, y + BOX_HEIGHT - 1, x + BOX_WIDTH, y + BOX_HEIGHT, 0x66FFFFFF);
        graphics.m_280509_(x, y, x + 1, y + BOX_HEIGHT, 0x66FFFFFF);
        graphics.m_280509_(x + BOX_WIDTH - 1, y, x + BOX_WIDTH, y + BOX_HEIGHT, 0x66FFFFFF);

        // Header line: giantess name (left) + numeric rage (right)
        String label = RageHudData.name() + String.format(" %.0fm", RageHudData.distance());
        String valueText = String.format("%.0f/%.0f", rage, maxRage);
        int valueWidth = font.m_92895_(valueText);

        graphics.m_280056_(font, trimToWidth(font, label, BOX_WIDTH - valueWidth - 14), x + 5, y + 4, 0xFFEFEFEF, true);
        graphics.m_280056_(font, valueText, x + BOX_WIDTH - valueWidth - 5, y + 4, pickColor(ratio), true);

        // Rage progress bar
        int barX = x + 5;
        int barY = y + 16;
        int barW = BOX_WIDTH - 10;
        int fillW = (int) Math.round(barW * ratio);

        graphics.m_280509_(barX, barY, barX + barW, barY + BAR_HEIGHT, 0xCC222228);
        if (fillW > 0) {
            graphics.m_280509_(barX, barY, barX + fillW, barY + BAR_HEIGHT, pickColor(ratio));
            // Subtle top highlight
            graphics.m_280509_(barX, barY, barX + fillW, barY + 2, 0x44FFFFFF);
        }
    }

    private static int pickColor(double ratio) {
        if (ratio >= 0.8) {
            return 0xFFE83B3B; // High rage: red
        } else if (ratio >= 0.5) {
            return 0xFFF28C28; // Medium rage: orange
        }
        return 0xFFF2C94C;     // Low rage: warm yellow
    }

    private static String trimToWidth(Font font, String text, int maxWidth) {
        if (font.m_92895_(text) <= maxWidth) return text;
        String ellipsis = "..";
        int limit = maxWidth - font.m_92895_(ellipsis);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (font.m_92895_(sb.toString() + c) > limit) break;
            sb.append(c);
        }
        return sb + ellipsis;
    }
}
