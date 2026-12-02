package top.cnpcysmcompat.mixin.ysm;

import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcysmcompat.compat.ysm.YsmSelectorBridge;

@Mixin(Screen.class)
@OnlyIn(Dist.CLIENT)
public abstract class YsmSelectorCloseMixin {
    @Inject(method = "m_7379_", at = @At("HEAD"), cancellable = true, remap = false)
    private void cnpc$returnFromYsmSelector(CallbackInfo ci) {
        if (YsmSelectorBridge.close((Screen) (Object) this)) {
            ci.cancel();
        }
    }
}
