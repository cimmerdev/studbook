package cimmerdev.studbook.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.NotNull;

public class MultiLineTextWidget extends AbstractWidget {
    private MultiLineLabel label;
    private Font font;
    private int color;
    private int maxWidth;
    private boolean isCentered;

    public MultiLineTextWidget(Component message, Font font) {
        this(0, 0, font.width(message.getVisualOrderText()), message, font, 0xFFFFFF);
    }

    public MultiLineTextWidget(int x, int y, int width, Component message, Font font, int color) {
        super(x, y, width, 0, message);
        this.font = font;
        this.color = color;
        this.maxWidth = width;
        this.isCentered = false;
        this.label = MultiLineLabel.create(font, message, width);
        this.height = this.label.getLineCount() * font.lineHeight;
    }

    public Font getFont() { return font; }

    @Override
    public int getWidth() {
        return font.width(getMessage().getVisualOrderText());
    }

    @Override
    public int getHeight() {
        return label.getLineCount() * font.lineHeight;
    }

    public void setMaxWidth(int maxWidth) { this.maxWidth = maxWidth; label = MultiLineLabel.create(font, getMessage(), maxWidth); }

    public void setCentered(boolean centered) {
        isCentered = centered;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void setMessage(@NotNull Component message) {
        super.setMessage(message);
        this.setWidth(this.getFont().width(message.getVisualOrderText()));
        label = MultiLineLabel.create(font, message, maxWidth);
    }

    @Override
    public void renderButton(@NotNull PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        if(isCentered) {
            //int finalWidth = Math.min(font.width(getMessage()), maxWidth);
            label.renderCentered(poseStack, x + (getWidth()/2), y, font.lineHeight, color);
        }
        else label.renderLeftAligned(poseStack, x, y, font.lineHeight, color);

    }

    public void renderWithHoverEffect(@NotNull PoseStack poseStack, int mouseX, int mouseY, float partialTick, LineageScreen screen) {
        super.render(poseStack, mouseX, mouseY, partialTick);

        if (isMouseOver(mouseX, mouseY)) {
            int relativeX = mouseX - this.x;
            Style hoveredStyle = this.getFont().getSplitter().componentStyleAtWidth(this.getMessage(), relativeX);
            if(hoveredStyle != null && hoveredStyle.getHoverEvent() != null) {
                screen.renderHoverEffect(poseStack, hoveredStyle, mouseX, mouseY);
            }
        }
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput narration) {
        this.defaultButtonNarrationText(narration);
    }
}
