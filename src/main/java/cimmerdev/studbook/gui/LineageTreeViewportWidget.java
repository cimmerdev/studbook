package cimmerdev.studbook.gui;

import cimmerdev.studbook.Studbook;
import cimmerdev.studbook.data.NodeWidgetData;
import cimmerdev.studbook.util.GuiRenderTypes;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import cimmerdev.studbook.util.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Matrix4f;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static cimmerdev.studbook.gui.LineageScreen.NODE_HEIGHT;
import static cimmerdev.studbook.gui.LineageScreen.NODE_WIDTH;

public class LineageTreeViewportWidget extends AbstractWidget {

    // Nodes list
    private final Map<UUID, LineageNodeWidget> nodes = new HashMap<>();
    Set<UUID> visibleNodes = new HashSet<>();
    UUID selectedNode;

    // "camera" controls
    private float offsetX = 0;
    private float offsetY = 0;
    private float zoomScale = 0.5f;
    private static final float MIN_ZOOM = 0.05f;
    private static final float MAX_ZOOM = 1.0f;

    int LINE_COLOR_DEFAULT = 0xFF8b8b8b;
    int LINE_COLOR_SELECTED = 0xFFFFFFFF;

    private static final ResourceLocation BACKGROUND_TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/advancements/backgrounds/husbandry.png");

    private final LineageScreen screen;

    public LineageTreeViewportWidget(int x, int y, int width, int height, LineageScreen sc, List<NodeWidgetData> nodesInput) {
        super(x, y, width, height, new TextComponent("Lineage Viewport"));
        screen = sc;
        for (NodeWidgetData node : nodesInput) {
            nodes.put(node.uuid, new LineageNodeWidget(node.getX(), node.getY(), NODE_WIDTH, NODE_HEIGHT, node));
        }
    }

    @Override
    public void renderButton(@NotNull PoseStack poseStack, int mouseX, int mouseY, float partialTick) {

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(0.5f, 0.5f, 0.5f, 1.0f);
        RenderSystem.setShaderTexture(0, BACKGROUND_TEXTURE);
        blit(
                poseStack,
                this.x, this.y,
                (offsetX) * -1, (offsetY) * -1,
                this.width, this.height,
                16, 16
        );
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

        Window window = Minecraft.getInstance().getWindow();
        double scale = window.getGuiScale();

        int scissorX = (int) (this.x * scale);
        int scissorY = (int) (window.getHeight() - (this.y + height) * scale);
        int scissorWidth = (int) (width * scale);
        int scissorHeight = (int) (height * scale);

        //RenderSystem.enableScissor(scissorX, scissorY, scissorWidth, scissorHeight);
        poseStack.pushPose();
        poseStack.translate(this.x + offsetX, this.y + offsetY, 0);
        poseStack.scale(zoomScale, zoomScale, 1.0f);
        int transformedMouseX = (int) ((mouseX - this.x - offsetX) / zoomScale);
        int transformedMouseY = (int) ((mouseY - this.y - offsetY) / zoomScale);
        boolean mouseInViewport = this.isHoveredOrFocused();

        visibleNodes.clear();
        for(Map.Entry<UUID, LineageNodeWidget> entry : nodes.entrySet()) {
            if (isNodeVisible(entry.getValue(), this.x, this.y, this.getWidth(), this.getHeight())) {
                visibleNodes.add(entry.getKey());

                //draw lines between parents and children
                UUID parentAId = entry.getValue().data.parentA;
                UUID parentBId = entry.getValue().data.parentB;
                if (entry.getKey() != selectedNode)
                {
                    drawLinesBetweenParentsAndChild(poseStack, parentAId, parentBId, entry.getValue(), LINE_COLOR_DEFAULT);
                }
                //draw children lines as well even if they're not visible
                for (UUID uuid : entry.getValue().data.children) {
                    if (nodes.get(uuid) != null) drawLinesBetweenParentsAndChild(poseStack, nodes.get(uuid).data.parentA, nodes.get(uuid).data.parentB, nodes.get(uuid), LINE_COLOR_DEFAULT);
                    else Studbook.LOGGER.warn("[Studbook] Error accessing record data for child entity({}) of parent entity({}) on client.", uuid, entry.getKey());
                }
            }
        }
        //draw selected node's connection separately to make sure it's always on top
        drawLinesBetweenParentsAndChild(poseStack, nodes.get(selectedNode).data.parentA, nodes.get(selectedNode).data.parentB, nodes.get(selectedNode), LINE_COLOR_SELECTED);

        for(UUID id : visibleNodes) {
            nodes.get(id).setPoseStackTransforms(offsetX, offsetY, zoomScale);
            nodes.get(id).render(poseStack,
                    mouseInViewport ? transformedMouseX : -9999,
                    mouseInViewport ? transformedMouseY : -9999,
                    partialTick
            );
        }
        poseStack.popPose();
        RenderSystem.disableScissor();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.isMouseOver(mouseX, mouseY)) {
            this.offsetX = (float) (this.offsetX + dragX);
            this.offsetY = (float) (this.offsetY + dragY);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.isMouseOver(mouseX, mouseY)) {
            double oldZoom = this.zoomScale;

            this.zoomScale = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, this.zoomScale + ((float)delta * 0.1f)));

            double zoomFactor = this.zoomScale / oldZoom;
            double localMouseX = mouseX - x - offsetX;
            double localMouseY = mouseY - y - offsetY;
            this.offsetX = (float) (this.offsetX - (localMouseX * zoomFactor - localMouseX));
            this.offsetY = (float) (this.offsetY - (localMouseY * zoomFactor - localMouseY));

            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.isMouseOver(mouseX, mouseY)) {
            double transformedMouseX = (mouseX - x - offsetX) / zoomScale;
            double transformedMouseY = (mouseY - y - offsetY) / zoomScale;

            for (Map.Entry<UUID, LineageNodeWidget> entry : nodes.entrySet()) {
                LineageNodeWidget node = entry.getValue();
                if (transformedMouseX >= node.x && transformedMouseX < node.x + node.getWidth() &&
                        transformedMouseY >= node.y && transformedMouseY < node.y + node.getHeight()) {
                    selectNode(node.data.uuid);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    public void selectNode(UUID uuid) {
        for(Map.Entry<UUID, LineageNodeWidget> entry : nodes.entrySet()) { entry.getValue().setSelected(false); }
        LineageNodeWidget node = nodes.get(uuid);
        node.setSelected(true);
        selectedNode = node.data.uuid;
        screen.OnNodeSelected(node.data);
    }

    private boolean isNodeVisible(LineageNodeWidget node, int viewX, int viewY, int viewWidth, int viewHeight) {
//        double nodeTrueX = node.x * zoomScale + x + offsetX;
//        double nodeTrueY = node.y * zoomScale + y + offsetY;
//
//        double nodeTrueWidth = node.getWidth() * zoomScale;
//        double nodeTrueHeight = node.getHeight() * zoomScale;
//
//        if (nodeTrueX + nodeTrueWidth <= viewX) return false;
//        if (nodeTrueX >= viewX + viewWidth) return false;
//        if (nodeTrueY + nodeTrueHeight <= viewY) return false;
//        if (nodeTrueY >= viewY + viewHeight) return false;
        return true;
    }

    public void centerOnNode(UUID uuid) {
        LineageNodeWidget targetNode = nodes.get(uuid);
        float viewportCenterX = this.x + (this.width / 2f);
        float viewportCenterY = this.y + (this.height / 2f);
        float nodeCenterX = targetNode.x + (targetNode.getWidth() / 2f);
        float nodeCenterY = targetNode.y + (targetNode.getHeight() / 2f);
        this.offsetX = viewportCenterX - this.x - (nodeCenterX * zoomScale);
        this.offsetY = viewportCenterY - this.y - (nodeCenterY * zoomScale);
    }

    public void drawLinesBetweenParentsAndChild(PoseStack poseStack, UUID parentAId, UUID parentBId, LineageNodeWidget child, int lineColor)
    {
        if(parentAId != null) {
            LineageNodeWidget parentA = nodes.get(parentAId);
            if (parentA != null) { drawLineBetweenNodes(poseStack, parentA, child, 2.f, Color.fromHex(0xFF000000)); }
        }
        if(parentBId != null) {
            LineageNodeWidget parentB = nodes.get(parentBId);
            if (parentB != null) { drawLineBetweenNodes(poseStack, parentB, child, 2.f, Color.fromHex(0xFF000000)); }
        }
        // We separate outer and inner lines render to prevent outline borders between two parents of the same node
        if(parentAId != null) {
            LineageNodeWidget parentA = nodes.get(parentAId);
            if (parentA != null) { drawLineBetweenNodes(poseStack, parentA, child, 1.f, Color.fromHex(lineColor)); }
        }
        if(parentBId != null) {
            LineageNodeWidget parentB = nodes.get(parentBId);
            if (parentB != null) { drawLineBetweenNodes(poseStack, parentB, child, 1.f, Color.fromHex(lineColor)); }
        }
        Minecraft.getInstance().renderBuffers().bufferSource().endBatch(GuiRenderTypes.GUI);
    }

    public void drawLineBetweenNodes(PoseStack poseStack, LineageNodeWidget nodeParent, LineageNodeWidget nodeChild, float lineWidth, Color color) {

        // nodeA implied to be above nodeB
        int nodeAX = nodeParent.x + nodeParent.getWidth() / 2;
        int nodeAY = nodeParent.y + nodeParent.getHeight() / 2;
        int nodeBX = nodeChild.x + nodeChild.getWidth() / 2;
        int nodeBY = nodeChild.y + nodeChild.getHeight() / 2;
        int nodeMidY = nodeBY - (LineageScreen.NODE_HEIGHT + LineageScreen.NODE_PADDING);

        Matrix4f matrix = poseStack.last().pose();
        drawLineFromAtoB(poseStack, matrix, nodeAX, nodeAY, nodeBX, nodeBY, nodeMidY, lineWidth, color);

        Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
    }

    private void drawLineFromAtoB(PoseStack graphics, Matrix4f matrix, int nodeAX, int nodeAY, int nodeBX, int nodeBY, float halfLineWidth, Color color) {
        VertexConsumer buffer = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(GuiRenderTypes.GUI);
        int nodeMidY = nodeAY + (nodeBY - nodeAY) / 2;
        drawInternalQuad(buffer, matrix, nodeAX - halfLineWidth, nodeAY, nodeAX + halfLineWidth, nodeMidY, color.r, color.g, color.b, color.a);
        float minX = Math.min(nodeAX, nodeBX) - halfLineWidth;
        float maxX = Math.max(nodeAX, nodeBX) + halfLineWidth;
        // horizontal connector box
        drawInternalQuad(buffer, matrix, minX, nodeMidY - halfLineWidth, maxX, nodeMidY + halfLineWidth, color.r, color.g, color.b, color.a);
        // vertical box between child and horizontal line
        drawInternalQuad(buffer, matrix, nodeBX - halfLineWidth, nodeMidY, nodeBX + halfLineWidth, nodeBY, color.r, color.g, color.b, color.a);
    }

    private void drawLineFromAtoB(PoseStack graphics, Matrix4f matrix, int nodeAX, int nodeAY, int nodeBX, int nodeBY, int nodeMidY, float halfLineWidth, Color color) {
        VertexConsumer buffer = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(GuiRenderTypes.GUI);
        drawInternalQuad(buffer, matrix, nodeAX - halfLineWidth, nodeAY, nodeAX + halfLineWidth, nodeMidY, color.r, color.g, color.b, color.a);
        float minX = Math.min(nodeAX, nodeBX) - halfLineWidth;
        float maxX = Math.max(nodeAX, nodeBX) + halfLineWidth;
        // horizontal connector box
        drawInternalQuad(buffer, matrix, minX, nodeMidY - halfLineWidth, maxX, nodeMidY + halfLineWidth, color.r, color.g, color.b, color.a);
        // vertical box between child and horizontal line
        drawInternalQuad(buffer, matrix, nodeBX - halfLineWidth, nodeMidY, nodeBX + halfLineWidth, nodeBY, color.r, color.g, color.b, color.a);
    }


    private void drawInternalQuad(VertexConsumer buffer, Matrix4f matrix, float minX, float minY, float maxX, float maxY, int r, int g, int b, int a) {
        buffer.vertex(matrix, minX, maxY, 0.0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, maxX, maxY, 0.0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, maxX, minY, 0.0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, minX, minY, 0.0F).color(r, g, b, a).endVertex();
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput narrationOutput) {
        this.defaultButtonNarrationText(narrationOutput);
    }
}
