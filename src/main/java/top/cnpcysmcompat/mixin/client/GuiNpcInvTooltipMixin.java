package top.cnpcysmcompat.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import noppes.npcs.client.gui.mainmenu.GuiNPCInv;
import noppes.npcs.shared.client.gui.components.GuiBasicContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiNPCInv.class, remap = false)
@OnlyIn(Dist.CLIENT)
public abstract class GuiNpcInvTooltipMixin {
    @Inject(method = "m_88315_(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("TAIL"),
            remap = false)
    private void cnpc$renderSlotTooltipAboveNpc(GuiGraphics graphics, int mouseX, int mouseY,
                                                float partialTicks, CallbackInfo ci) {
        GuiBasicContainer<?> screen = (GuiBasicContainer<?>) (Object) this;
        if (screen.hasSubGui()) {
            return;
        }
        graphics.flush();
        graphics.pose().pushPose();
        try {
            // CNPC's entity preview writes closer depth than the ordinary tooltip layer.
            graphics.pose().translate(0.0F, 0.0F, 2000.0F);
            screen.m_280072_(graphics, mouseX, mouseY);
            graphics.flush();
        } finally {
            graphics.pose().popPose();
        }
    }
}
