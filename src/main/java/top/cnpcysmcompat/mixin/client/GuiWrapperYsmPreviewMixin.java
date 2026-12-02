package top.cnpcysmcompat.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import noppes.npcs.client.gui.custom.components.CustomGuiEntityDisplay;
import noppes.npcs.shared.client.gui.components.GuiWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.cnpcysmcompat.compat.ysm.YsmFacade;

@Mixin(value = GuiWrapper.class, remap = false)
public abstract class GuiWrapperYsmPreviewMixin {
    // Scope the caller: CNPCPlus can cancel/replace drawEntity before its native draw.
    @Redirect(method = "drawNpc(Lnet/minecraft/client/gui/GuiGraphics;"
            + "Lnet/minecraft/world/entity/LivingEntity;IIFIII)V",
            at = @At(value = "INVOKE", target = "Lnoppes/npcs/client/gui/custom/components/"
                    + "CustomGuiEntityDisplay;drawEntity(Lnet/minecraft/client/gui/GuiGraphics;"
                    + "Lnet/minecraft/world/entity/Entity;IIFIIIFF)V"))
    private void cnpc$isolateYsmPreview(GuiGraphics graphics, Entity entity, int x, int y,
                                       float zoom, int rotation, int mouseX, int mouseY,
                                       float left, float top) {
        YsmFacade.renderPreview(() -> CustomGuiEntityDisplay.drawEntity(graphics, entity,
                x, y, zoom, rotation, mouseX, mouseY, left, top));
    }

    @Redirect(method = "drawNpc(Lnet/minecraft/client/gui/GuiGraphics;"
            + "Lnet/minecraft/world/entity/LivingEntity;IIFIIIZ)V",
            at = @At(value = "INVOKE", target = "Lnoppes/npcs/client/gui/custom/components/"
                    + "CustomGuiEntityDisplay;drawEntity(Lnet/minecraft/client/gui/GuiGraphics;"
                    + "Lnet/minecraft/world/entity/Entity;IIFIIIFFZZ)V"))
    private void cnpc$isolateYsmCursorPreview(GuiGraphics graphics, Entity entity, int x, int y,
                                             float zoom, int rotation, int mouseX, int mouseY,
                                             float left, float top, boolean follow, boolean riders) {
        YsmFacade.renderPreview(() -> CustomGuiEntityDisplay.drawEntity(graphics, entity,
                x, y, zoom, rotation, mouseX, mouseY, left, top, follow, riders));
    }
}
