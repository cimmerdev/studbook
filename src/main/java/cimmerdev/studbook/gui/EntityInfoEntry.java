package cimmerdev.studbook.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;

import static cimmerdev.studbook.gui.EntityInfoScrollPanel.ENTRIES_PADDING;
import static cimmerdev.studbook.gui.LineageScreen.FONT;
import static cimmerdev.studbook.gui.LineageScreen.FONT_LINE_HEIGHT;

public class EntityInfoEntry {

    private final MutableComponent displayText;

    public EntityInfoEntry(Component key, Component value) {
        Style keyStyle = key.getStyle();
        this.displayText = new TextComponent("")
                .append(key)
                .append(new TextComponent(": ").withStyle(keyStyle))
                .append(value);
    }

    public void render(PoseStack PoseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver) {
        FONT.draw(PoseStack, displayText, left + ENTRIES_PADDING, top, 0xFFFFFF);
    }

    public final int GetHeight()
    {
        return FONT_LINE_HEIGHT;
    }
}
