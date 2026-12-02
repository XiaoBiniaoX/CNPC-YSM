package top.cnpcysmcompat.mixin.ysm;

import com.elfmcys.yesstevemodel.O0o0oOO0OOO0O0OooOooOo0o;
import com.elfmcys.yesstevemodel.o0OOO0o0o0OOo000oO00o00O;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.cnpcysmcompat.compat.ysm.YsmSelectorBridge;
import top.cnpcysmcompat.compat.ysm.YsmFacade;

@Mixin(value = O0o0oOO0OOO0O0OooOooOo0o.class, remap = false)
public abstract class YsmPlayerModelScreenMixin {
    @Redirect(
            method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lnet/minecraft/client/gui/GuiGraphics;"
                    + "Lcom/elfmcys/yesstevemodel/o0OOO0o0o0OOo000oO00o00O;)V",
            at = @At(value = "INVOKE", target = "Lcom/elfmcys/yesstevemodel/o0OOO0o0o0OOo000oO00o00O;"
                    + "ooooO0o00oO0Oo0OOo0O0O0o()Ljava/lang/String;"),
            require = 2,
            remap = false)
    private String cnpc$previewModelName(o0OOO0o0o0OOo000oO00o00O capability) {
        return YsmSelectorBridge.previewModel(capability.ooooO0o00oO0Oo0OOo0O0O0o());
    }

    @Redirect(
            // YSM 2.6.5 renders the preview in this helper, not in Screen.render itself.
            method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;"
                            + "m_274545_(Lnet/minecraft/client/gui/GuiGraphics;IIIFF"
                            + "Lnet/minecraft/world/entity/LivingEntity;)V",
                    remap = false),
            remap = false)
    private void cnpc$renderNpcPreview(GuiGraphics graphics, int x, int y, int size,
                                       float mouseX, float mouseY, LivingEntity player) {
        YsmFacade.renderPreview(() -> InventoryScreen.renderEntityInInventoryFollowsMouse(
                graphics, x, y, size, mouseX, mouseY, YsmSelectorBridge.previewEntity(player)));
    }
}
