package top.cnpcysmcompat.mixin.ysm;

import com.elfmcys.yesstevemodel.O00000oOo0o0o00OOoo0O0oo;
import com.elfmcys.yesstevemodel.o0o0oO0O0oo00o000000OOOO;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcysmcompat.compat.ysm.YsmSelectorBridge;

@Mixin(value = o0o0oO0O0oo00o000000OOOO.class, remap = false)
public abstract class YsmModelCardMixin {
    @Shadow @Final protected O00000oOo0o0o00OOoo0O0oo O00OOOooOoooOoo0o0o0oO0O;

    @Inject(method = "m_5691_", at = @At("HEAD"), cancellable = true, remap = false)
    private void cnpc$routeNpcModelSelection(CallbackInfo ci) {
        if (YsmSelectorBridge.hasPendingSelection()
                && YsmSelectorBridge.select(
                        this.O00OOOooOoooOoo0o0o0oO0O.ooooO0o00oO0Oo0OOo0O0O0o(),
                        this.O00OOOooOoooOoo0o0o0oO0O.oOoO0Oo0oO0o00O0oO0ooooo())) {
            ci.cancel();
        }
    }
}
