package top.cnpcysmcompat.editor.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import noppes.npcs.entity.EntityNPCInterface;
import org.joml.Matrix4f;
import top.cnpcysmcompat.CnpcYsmCompat;
import top.cnpcysmcompat.editor.NpcAppearance;
import top.cnpcysmcompat.editor.NpcAppearanceNetwork;
import top.cnpcysmcompat.editor.NpcAppearanceWand;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * NPC adaptation of ModelYSM-1.0.0's OfficialRouletteScreen.
 * Preserves its wheel, flat controls, configuration panel and roulette sprites.
 * ModelYSM's entity store, player state and network are replaced with this NPC's services.
 */
public final class NpcYsmRouletteScreen extends Screen {
    private static final float SLICE = (float) (Math.PI / 4);
    private static final float GAP = 0.034906585F;
    private static final int COLOR_TEXT = 15986656;
    private static final int COLOR_BG = -1879048192;
    private static final int COLOR_BG_HOVER = -251678464;
    private static final int COLOR_CFG_IDLE = 1879101183;
    private static final int COLOR_CFG_HOVER = -268382465;
    private static final int COLOR_CHECKBOX_BG = -280804798;
    private static final ResourceLocation TEX = new ResourceLocation(CnpcYsmCompat.MOD_ID, "textures/gui/roulette.png");
    private final EntityNPCInterface npc;
    private final String model;
    private final NpcModelManifest manifest;
    private final CompoundTag edits;
    private final Map<String, String> props = new LinkedHashMap<>();
    private String submenu;
    private int page;
    private int centerX, centerY;
    private int hoveredIndex = -1;
    private int hoveredConfigIndex = -1;
    private NpcModelManifest.ConfigGroup configGroup;
    private int configScroll, configScrollMax;
    private NpcModelManifest.Form dragForm;
    private float dragValue;

    public NpcYsmRouletteScreen(EntityNPCInterface npc, String model) {
        super(Component.translatable("cnpcysmcompat.editor.wheel"));
        this.npc = npc;
        this.model = model;
        this.manifest = NpcModelManifest.load(model);
        this.edits = NpcAppearance.values(npc, model).copy();
    }

    @Override protected void init() {
        clearWidgets();
        centerX = width / 2 - 70;
        centerY = height / 2 - 8;
        props.clear();
        props.putAll(submenu == null ? manifest.root() : manifest.groups().getOrDefault(submenu, Map.of()));
        page = Math.min(page, Math.max(0, (props.size() - 1) / 8));
        addRenderableWidget(new NpcWheelButton(centerX + 125, centerY - 102, 30, 30, Component.literal("<"), b -> prevPage()));
        addRenderableWidget(new NpcWheelButton(centerX + 240, centerY - 102, 30, 30, Component.literal(">"), b -> nextPage()));
        addRenderableWidget(new NpcWheelButton(centerX + 125, centerY - 70, 145, 22, Component.translatable("cnpcysmcompat.editor.back"), b -> back()));
        if (configGroup != null) {
            addRenderableWidget(new NpcWheelButton(centerX + 242, centerY - 46, 28, 60, Component.literal("↑"), b -> scrollConfig(-50)));
            addRenderableWidget(new NpcWheelButton(centerX + 242, centerY + 50, 28, 60, Component.literal("↓"), b -> scrollConfig(50)));
        }
    }

    private void prevPage() {
        if (page > 0) { page--; hoveredIndex = hoveredConfigIndex = -1; }
    }

    private void nextPage() {
        if (page + 1 < (props.size() - 1) / 8 + 1) { page++; hoveredIndex = hoveredConfigIndex = -1; }
    }

    private List<Map.Entry<String, String>> pageEntries() {
        List<Map.Entry<String, String>> entries = new ArrayList<>(props.entrySet());
        int start = Math.min(page * 8, entries.size());
        return entries.subList(start, Math.min(start + 8, entries.size()));
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void tick() {
        if (!npc.isAlive() || minecraft.player == null || !NpcAppearanceWand.isHeldBy(minecraft.player)
                || minecraft.player.distanceToSqr(npc) > 64 || !model.equals(NpcAppearance.model(npc))) onClose();
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        String root = Component.translatable("cnpcysmcompat.editor.root").getString();
        String path = submenu == null ? root : root + " > " + submenu;
        g.drawCenteredString(font, Component.translatable("cnpcysmcompat.editor.path", path), centerX + 195, centerY - 100, 16777215);
        if (dragForm != null) updateDrag(mouseX);
        renderRadialBackground(g, mouseX, mouseY);
        renderRadialButtons(g);
        renderPageInfo(g);
        super.render(g, mouseX, mouseY, partialTick);
        if (submenu == null) g.drawCenteredString(font, getTitle(), centerX, centerY - 4, COLOR_TEXT);
        if (configGroup != null) renderConfigPanel(g, mouseX, mouseY);
        if (props.isEmpty()) {
            g.drawCenteredString(font, Component.translatable(manifest.available() ? "cnpcysmcompat.editor.empty"
                    : "cnpcysmcompat.editor.unsupported_manifest"), centerX, centerY + 130, 11184810);
        }
    }

    private void renderPageInfo(GuiGraphics g) {
        int pages = Math.max(1, (props.size() - 1) / 8 + 1);
        g.fill(centerX + 157, centerY - 87, centerX + 238, centerY - 72, 0, -822083584);
        g.drawCenteredString(font, String.format(Locale.ROOT, "%d/%d", page + 1, pages), centerX + 197, centerY - 83, ChatFormatting.AQUA.getColor());
    }

    private void renderRadialBackground(GuiGraphics g, int mouseX, int mouseY) {
        if (props.isEmpty()) return;
        // Finish queued GUI text before drawing the reference's immediate-mode wheel.
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buffer = tess.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Matrix4f matrix = g.pose().last().pose();
        float angle = (float) Mth.atan2(mouseY - centerY, mouseX - centerX);
        if (angle < 0) angle += (float) (Math.PI * 2);
        float radius = Mth.sqrt(Mth.square(mouseY - centerY) + Mth.square(mouseX - centerX));
        List<Map.Entry<String, String>> entries = pageEntries();
        hoveredIndex = hoveredConfigIndex = -1;
        for (int i = 0; i < entries.size(); i++) {
            float a0 = SLICE * i + GAP;
            float a1 = SLICE * (i + 1) - GAP;
            boolean config = entries.get(i).getValue().startsWith("#");
            boolean hover = a0 < angle && angle < a1 && radius > 50 && radius < 100;
            if (hover) hoveredIndex = page * 8 + i;
            if (config) {
                if (hover) {
                    drawSegment(buffer, matrix, 50, 115, a0, a1, COLOR_BG_HOVER);
                    drawSegment(buffer, matrix, 25, 50, a0, a1, COLOR_BG);
                } else drawSegment(buffer, matrix, 25, 105, a0, a1, COLOR_BG);
                boolean configHover = a0 < angle && angle < a1 && radius > 20 && radius < 50;
                if (configHover) hoveredConfigIndex = page * 8 + i;
                drawSegment(buffer, matrix, configHover ? 15 : 25, 50, a0, a1, configHover ? COLOR_CFG_HOVER : COLOR_CFG_IDLE);
            } else drawSegment(buffer, matrix, 25, hover ? 115 : 105, a0, a1, hover ? COLOR_BG_HOVER : COLOR_BG);
        }
        tess.end();
        RenderSystem.disableBlend();
    }

    private void drawSegment(BufferBuilder b, Matrix4f matrix, float inner, float outer, float a0, float a1, int color) {
        float alpha = (color >>> 24 & 255) / 255F;
        float red = (color >>> 16 & 255) / 255F;
        float green = (color >>> 8 & 255) / 255F;
        float blue = (color & 255) / 255F;
        b.vertex(matrix, centerX + outer * Mth.cos(a0), centerY + outer * Mth.sin(a0), 0).color(red, green, blue, alpha).endVertex();
        b.vertex(matrix, centerX + inner * Mth.cos(a0), centerY + inner * Mth.sin(a0), 0).color(red, green, blue, alpha).endVertex();
        b.vertex(matrix, centerX + inner * Mth.cos(a1), centerY + inner * Mth.sin(a1), 0).color(red, green, blue, alpha).endVertex();
        b.vertex(matrix, centerX + outer * Mth.cos(a1), centerY + outer * Mth.sin(a1), 0).color(red, green, blue, alpha).endVertex();
    }

    private void renderRadialButtons(GuiGraphics g) {
        float angle = (float) (Math.PI / 8);
        for (var entry : pageEntries()) {
            String key = entry.getKey(), label = entry.getValue();
            int x = (int) (centerX + 65 * Mth.cos(angle));
            int labelY = (int) (centerY + 65 * Mth.sin(angle) - 4.5F);
            if (label.startsWith("#")) {
                var config = findConfigGroup(label.substring(1));
                if (config != null) label = config.name();
                g.drawCenteredString(font, Component.literal("⚙").withStyle(ChatFormatting.BOLD, ChatFormatting.GOLD),
                        (int) (centerX + 35 * Mth.cos(angle)), (int) (centerY + 35 * Mth.sin(angle) - 4.5F), 16777215);
            }
            if (label.isBlank()) label = key.replaceFirst("^#", "");
            var text = Component.literal(label);
            if (key.startsWith("#")) text.withStyle(ChatFormatting.RED);
            List<FormattedCharSequence> lines = font.split(text, 50);
            int lineY = labelY - lines.size() * 9 + 2;
            for (FormattedCharSequence line : lines) {
                g.drawCenteredString(font, line, x, lineY, COLOR_TEXT);
                lineY += 9;
            }
            if (submenu == null) g.drawCenteredString(font, Component.translatable("cnpcysmcompat.editor.none").withStyle(ChatFormatting.YELLOW), x, labelY + 4, COLOR_TEXT);
            angle += SLICE;
        }
    }

    private NpcModelManifest.ConfigGroup findConfigGroup(String token) {
        String id = token.startsWith("#") ? token.substring(1) : token;
        var group = manifest.buttons().get(id);
        if (group != null) return group;
        for (var candidate : manifest.buttons().values()) if (candidate.name().equalsIgnoreCase(id)) return candidate;
        return null;
    }

    private void showConfigGroup(NpcModelManifest.ConfigGroup group) {
        configGroup = group;
        configScroll = configScrollMax = 0;
        dragForm = null;
        rebuildWidgets();
    }

    private void scrollConfig(int delta) { configScroll = Mth.clamp(configScroll + delta, 0, configScrollMax); }

    private List<Row> layoutConfig() {
        List<Row> rows = new ArrayList<>();
        if (configGroup == null) return rows;
        int rel = -46, x = centerX + 125;
        for (var form : configGroup.forms()) {
            int y = centerY + rel - configScroll;
            switch (form.type()) {
                case "checkbox" -> {
                    rows.add(new Row(0, form, form.title(), x, y, 115, 12, varVal(form.key()) > .5F, 0, null));
                    rel += 14;
                }
                case "range" -> {
                    rows.add(new Row(1, form, form.title(), x, y, 115, 15, false, varVal(form.key()), null));
                    rel += 17;
                }
                case "radio" -> {
                    int maxWidth = 0;
                    for (String label : form.labels().keySet()) maxWidth = Math.max(maxWidth, font.width(label) + 16);
                    int cols = Math.max(1, 115 / (maxWidth == 0 ? 115 : maxWidth));
                    int optionWidth = Math.round(110F / cols);
                    int optionRows = (form.labels().size() - 1) / cols + 1;
                    int panelHeight = optionRows * 14 + 14;
                    rows.add(new Row(2, form, form.title(), x, y, 115, panelHeight, false, 0, null));
                    int index = 0;
                    for (var option : form.labels().entrySet()) {
                        rows.add(new Row(3, form, option.getKey(), x + 2 + index % cols * optionWidth,
                                y + 14 + index / cols * 14, optionWidth, 12, selected(form, option.getValue(), index), 0, option.getValue()));
                        index++;
                    }
                    rel += panelHeight + 3;
                }
            }
        }
        configScrollMax = Math.max(0, rel - 110);
        return rows;
    }

    private void renderConfigPanel(GuiGraphics g, int mouseX, int mouseY) {
        List<Row> rows = layoutConfig();
        int top = centerY - 46, bottom = centerY + 110;
        g.enableScissor(0, top, width, bottom);
        Row hovered = null;
        for (Row row : rows) {
            if (row.y + row.h < top || row.y > bottom) continue;
            boolean enabled = supported(row);
            boolean hover = hit(row, mouseX, mouseY);
            if (hover) hovered = row;
            int text = !enabled ? 0xFF888888 : hover ? -8054 : -1;
            switch (row.kind) {
                case 0, 3 -> {
                    g.fill(row.x, row.y, row.x + row.w, row.y + row.h, COLOR_CHECKBOX_BG);
                    g.blit(TEX, row.x, row.y, row.on ? 128F : 0F, 0F, row.w, row.h, 256, 256);
                    g.drawString(font, row.kind == 0 ? row.label : font.plainSubstrByWidth(row.label, row.w - 16), row.x + 14, row.y + 2, text, false);
                }
                case 1 -> {
                    boolean dragging = dragForm == row.form;
                    float value = dragging ? dragValue : row.value;
                    float min = (float) row.form.min(), max = (float) row.form.max();
                    float t = max == min ? 0 : Mth.clamp((value - min) / (max - min), 0, 1);
                    blitBorder(g, row.x, row.y, 0, 24, row.w, row.h, 200, 15, 2, 3, 2, 2);
                    blitBorder(g, row.x + (int) (t * (row.w - 8)), row.y, 0, !hover && !dragging ? 64 : 84, 8, row.h, 200, 15, 2, 3, 2, 2);
                    g.drawCenteredString(font, row.label + formatValue(value, (float) row.form.step()), row.x + row.w / 2, row.y + (row.h - 8) / 2, enabled ? 16777215 : 0x888888);
                }
                case 2 -> {
                    g.fill(row.x, row.y, row.x + row.w, row.y + row.h, -1876942816);
                    g.drawString(font, row.label, row.x + 4, row.y + 2, text, false);
                }
            }
        }
        g.disableScissor();
        if (configScrollMax > 0) {
            int trackHeight = bottom - top - 8;
            int barHeight = Math.max(16, trackHeight * 110 / (110 + configScrollMax));
            int barY = top + 4 + (int) ((trackHeight - barHeight) * ((float) configScroll / configScrollMax));
            g.fill(width - 6, top, width - 2, bottom, 805306368);
            g.fill(width - 6, barY, width - 2, barY + barHeight, -1869968758);
        }
        if (hovered != null && !supported(hovered)) g.renderTooltip(font,
                Component.translatable("cnpcysmcompat.editor.unsupported_form"), mouseX, mouseY);
    }

    private boolean hit(Row row, double x, double y) { return x >= row.x && x < row.x + row.w && y >= row.y && y < row.y + row.h; }

    private void blitBorder(GuiGraphics g, int x, int y, float u, float v, int w, int h,
                            int texWidth, int texHeight, int top, int bottom, int left, int right) {
        int fillerWidth = texWidth - left - right, fillerHeight = texHeight - top - bottom;
        int canvasWidth = w - left - right, canvasHeight = h - top - bottom;
        int xPasses = canvasWidth / fillerWidth, remWidth = canvasWidth % fillerWidth;
        int yPasses = canvasHeight / fillerHeight, remHeight = canvasHeight % fillerHeight;
        g.blit(TEX, x, y, u, v, left, top, 256, 256);
        g.blit(TEX, x + left + canvasWidth, y, u + left + fillerWidth, v, right, top, 256, 256);
        g.blit(TEX, x, y + top + canvasHeight, u, v + top + fillerHeight, left, bottom, 256, 256);
        g.blit(TEX, x + left + canvasWidth, y + top + canvasHeight, u + left + fillerWidth, v + top + fillerHeight, right, bottom, 256, 256);
        for (int i = 0; i < xPasses + (remWidth > 0 ? 1 : 0); i++) {
            int dw = i == xPasses ? remWidth : fillerWidth;
            g.blit(TEX, x + left + i * fillerWidth, y, u + left, v, dw, top, 256, 256);
            g.blit(TEX, x + left + i * fillerWidth, y + top + canvasHeight, u + left, v + top + fillerHeight, dw, bottom, 256, 256);
            for (int j = 0; j < yPasses + (remHeight > 0 ? 1 : 0); j++) {
                int dh = j == yPasses ? remHeight : fillerHeight;
                g.blit(TEX, x + left + i * fillerWidth, y + top + j * fillerHeight, u + left, v + top, dw, dh, 256, 256);
            }
        }
        for (int j = 0; j < yPasses + (remHeight > 0 ? 1 : 0); j++) {
            int dh = j == yPasses ? remHeight : fillerHeight;
            g.blit(TEX, x, y + top + j * fillerHeight, u, v + top, left, dh, 256, 256);
            g.blit(TEX, x + left + canvasWidth, y + top + j * fillerHeight, u + left + fillerWidth, v + top, right, dh, 256, 256);
        }
    }

    private static String formatValue(float value, float step) {
        if (step >= 1) return String.valueOf(Math.round(value));
        String text = String.format(Locale.ROOT, "%.2f", value);
        return text.endsWith("0") ? text.substring(0, text.length() - 1) : text;
    }

    private float varVal(String key) {
        if (edits.contains(key)) return edits.getFloat(key);
        for (String name : edits.getAllKeys()) if (name.equalsIgnoreCase(key)) return edits.getFloat(name);
        return 0;
    }

    private void sendVar(String key, double value) {
        var form = manifest.supportedForms().entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(key)).map(Map.Entry::getValue).findFirst().orElse(null);
        if (form == null) return;
        value = form.normalize(value);
        for (String existing : java.util.Set.copyOf(edits.getAllKeys())) {
            if (existing.equalsIgnoreCase(form.key())) edits.remove(existing);
        }
        edits.putDouble(form.key(), value);
        NpcAppearanceNetwork.request(npc, model, NpcAppearanceNetwork.CONFIGURE, form.key(), value);
    }

    // Numeric assignments are declared preset data, including multi-variable reset buttons.
    private Map<String, Double> assignments(String script) {
        return NpcModelManifest.literalAssignments(script);
    }

    private boolean selected(NpcModelManifest.Form form, String script, int index) {
        Map<String, Double> values = assignments(script);
        if (values == null) return false;
        return values.entrySet().stream().allMatch(e -> varVal(e.getKey()) == e.getValue().floatValue());
    }

    private boolean supported(Row row) {
        return row.kind == 2 || row.kind == 3 ? row.kind == 2 || assignments(row.script) != null : row.form.supported();
    }

    private void updateDrag(double mouseX) {
        for (Row row : layoutConfig()) {
            if (row.kind != 1 || row.form != dragForm) continue;
            float t = Mth.clamp((float) ((mouseX - (row.x + 4)) / (row.w - 8)), 0, 1);
            float value = (float) dragForm.normalize(dragForm.min() + t * (dragForm.max() - dragForm.min()));
            if (Math.abs(value - dragValue) > 1.0E-4F) {
                dragValue = value;
                sendVar(dragForm.key(), value);
            }
            break;
        }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (configGroup != null && mouseY >= centerY - 46 && mouseY < centerY + 110) {
            for (Row row : layoutConfig()) {
                if (!hit(row, mouseX, mouseY) || !supported(row)) continue;
                if (row.kind == 0) { sendVar(row.form.key(), row.on ? 0 : 1); return true; }
                if (row.kind == 1) { dragForm = row.form; dragValue = row.value; updateDrag(mouseX); return true; }
                if (row.kind == 3) { assignments(row.script).forEach(this::sendVar); return true; }
            }
        }
        List<Map.Entry<String, String>> entries = pageEntries();
        // Calculate from the click itself as well as rendering, so synthetic clicks and
        // slow frames use the same angular/gap hit regions as the official wheel.
        double angle = Math.atan2(mouseY - centerY, mouseX - centerX);
        if (angle < 0) angle += Math.PI * 2;
        double radius = Math.hypot(mouseX - centerX, mouseY - centerY);
        int slot = (int) (angle / SLICE);
        if (slot < entries.size() && angle > slot * SLICE + GAP && angle < (slot + 1) * SLICE - GAP) {
            var entry = entries.get(slot);
            if (radius > 50 && radius < 100) {
                if (entry.getKey().startsWith("#")) {
                    String sub = entry.getKey().substring(1);
                    if (sub.equals("return")) back();
                    else if (manifest.groups().containsKey(sub)) openSubmenu(sub);
                } else {
                    NpcAppearanceNetwork.request(npc, model, NpcAppearanceNetwork.PLAY, entry.getKey(), 0);
                    onClose();
                }
                return true;
            }
            if (radius > 20 && radius < 50 && entry.getValue().startsWith("#")) {
                var config = findConfigGroup(entry.getValue().substring(1));
                if (config != null) { showConfigGroup(config); return true; }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (dragForm != null) { updateDrag(x); return true; }
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        if (dragForm != null) { dragForm = null; return true; }
        return super.mouseReleased(x, y, button);
    }

    @Override public boolean mouseScrolled(double x, double y, double delta) {
        if (delta == 0) return super.mouseScrolled(x, y, delta);
        if (x < centerX + 110) { if (delta < 0) nextPage(); else prevPage(); }
        else if (configGroup != null) scrollConfig(delta < 0 ? 20 : -20);
        return true;
    }

    private void back() { if (submenu != null) openSubmenu(null); else onClose(); }

    private void openSubmenu(String id) {
        submenu = id;
        page = 0;
        hoveredIndex = hoveredConfigIndex = -1;
        configGroup = null;
        configScroll = configScrollMax = 0;
        dragForm = null;
        rebuildWidgets();
    }

    @Override public void onClose() { minecraft.setScreen(null); }

    private record Row(int kind, NpcModelManifest.Form form, String label, int x, int y, int w, int h,
                       boolean on, float value, String script) {}
}
