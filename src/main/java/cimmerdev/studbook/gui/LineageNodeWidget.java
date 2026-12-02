package cimmerdev.studbook.gui;

import cimmerdev.studbook.data.NodeWidgetData;
import cimmerdev.studbook.util.GuiUtilStudbook;
import cimmerdev.studbook.util.RenderEntityGUI;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.GL11;

import static cimmerdev.studbook.gui.LineageScreen.*;

public class LineageNodeWidget extends AbstractWidget {

    public final NodeWidgetData data;
    public boolean isSelected = false;
    LivingEntity entityToRender;

    private float offsetX = 0;
    private float offsetY = 0;
    private float zoom = 0.f;

    private static final int PADDING = 5;

    MultiLineTextWidget textWidget = new MultiLineTextWidget(getMessage(), net.minecraft.client.Minecraft.getInstance().font);
    MultiLineTextWidget iconsWidget = new MultiLineTextWidget(getMessage(), net.minecraft.client.Minecraft.getInstance().font);

    public LineageNodeWidget(int x, int y, int width, int height, NodeWidgetData data) {
        super(x, y, width, height, new TextComponent(data.name));
        this.data = data;
        Component message = new TextComponent("")
                .append(data.gender.getSymbol())
                .append(data.status.getStatusIcon());
        this.iconsWidget.setMessage(message);

        // Mob's name render
        int textX = x + (this.width / 3);
        int textY = y + PADDING + (FONT_LINE_HEIGHT / 2);
        int maxWidth = (this.width / 3 * 2) - PADDING;
        textWidget.setMaxWidth(maxWidth);
        textWidget.setPosition(textX, textY);
        iconsWidget.setMaxWidth(maxWidth);
        iconsWidget.setPosition((x + width - PADDING - iconsWidget.getWidth()*2)/2, (y + height - PADDING*2 - iconsWidget.getHeight())/2);

        this.entityToRender = this.data.getOrCreateClientEntity();
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {

        int textureU = 0;
        int textureV = 154;
        int cornerSize = 5;
        int textureSize = 26;
        float colorIntensity = this.isSelected ? 0.75f : 1.f;
        RenderSystem.setShaderColor(colorIntensity,colorIntensity, colorIntensity, 1.f);
         //node texture
        GuiUtilStudbook.drawContinuousTexturedBoxWithTint(
                poseStack,
                ADVANCEMENT_WIDGETS,
                this.x, this.y,
                textureU, textureV,
                this.width, this.height,
                textureSize, textureSize,
                cornerSize, cornerSize, cornerSize, cornerSize,
                0.f
        );
        // square for preview mesh
        GuiUtilStudbook.drawContinuousTexturedBoxWithTint(
                poseStack,
                ADVANCEMENT_WIDGETS,
                this.x + PADDING, this.y + PADDING,
                textureSize, textureV,
                this.width/3 - PADDING*2, this.width/3 - PADDING*2,
                textureSize, textureSize,
                cornerSize, cornerSize, cornerSize, cornerSize,
                0.f

        );
        RenderSystem.setShaderColor(1.f, 1.f, 1.f, 1.f);

        textWidget.render(poseStack, mouseX, mouseY, partialTick);

        int entityLocalX = this.x + this.width/3/2;
        int entityLocalY = this.y + this.height - PADDING*2 - PADDING/2;

        Vector4f pos = new Vector4f(entityLocalX, entityLocalY, 0.0f, 1.0f);
        pos.transform(poseStack.last().pose());

        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        //InventoryScreen.renderEntityInInventory((int)(pos.x()), (int)(pos.y()), (int)(20 * zoom), DEFAULT_ENTITY_POSE, DEFAULT_CAMERA_POSE, entityToRender);
        RenderEntityGUI.renderEntity((int)(pos.x()), (int)(pos.y()), (int)(20 * zoom), ENTITY_TILT, ENTITY_TURN, entityToRender);

        // Hover outline
        int borderColor = this.isHoveredOrFocused() ? 0xFFFFFFFF : 0x00A0A0A0;
        renderOutline(poseStack, x, y, this.width, this.height, borderColor);

        poseStack.pushPose();
        poseStack.scale(2.0f, 2.0f, 1.0f);
        iconsWidget.render(poseStack, mouseX, mouseY, partialTick);
        poseStack.popPose();
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
    }

    public static void renderOutline(PoseStack poseStack, int x, int y, int width, int height, int color) {
        fill(poseStack, x, y, x + width, y + 1, color);
        fill(poseStack, x, y + height - 1, x + width, y + height, color);
        fill(poseStack, x, y + 1, x + 1, y + height - 1, color);
        fill(poseStack, x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public void setPoseStackTransforms(float offsetX, float offsetY, float zoom) {
        this.zoom = zoom;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput narrationOutput) {
        this.defaultButtonNarrationText(narrationOutput);
    }
}
