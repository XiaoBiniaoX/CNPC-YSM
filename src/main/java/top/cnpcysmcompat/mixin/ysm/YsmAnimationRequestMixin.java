package top.cnpcysmcompat.mixin.ysm;

import com.elfmcys.yesstevemodel.OooOO0OOOoO0oOO0OOOO0Ooo;
import com.elfmcys.yesstevemodel.o0000OoOooO0oo0o0oooo0Oo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcysmcompat.compat.ysm.YsmFacade;

/** Observe the exact clip requested by a scoped native handler, including ConditionTAC overrides. */
@Mixin(targets = "com.elfmcys.yesstevemodel.OOOO0o0oo0o000oOOooOoOo0", remap = false)
public abstract class YsmAnimationRequestMixin {
    @Shadow @Final private o0000OoOooO0oo0o0oooo0Oo<?> oOOOo0OOO0ooooo0O00OO0o0;

    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Ljava/lang/String;Lcom/elfmcys/yesstevemodel/OooOO0OOOoO0oOO0OOOO0Ooo;)V",
            at = @At("HEAD"), remap = false)
    private void cnpcysm$requestedClip(String clip, OooOO0OOOoO0oOO0OOOO0Ooo loop, CallbackInfo ci) {
        YsmFacade.recordAnimationRequest(this.oOOOo0OOO0ooooo0O00OO0o0, clip);
    }

    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(FLcom/elfmcys/yesstevemodel/O0Oooo00oOo00O00OoOOOooO;Z)V",
            at = @At("RETURN"), remap = false)
    private void cnpcysm$actualPlayback(float time,
            com.elfmcys.yesstevemodel.O0Oooo00oOo00O00OoOOOooO<?> evaluator, boolean update, CallbackInfo ci) {
        YsmFacade.recordPlayback(this.oOOOo0OOO0ooooo0O00OO0o0, this, time);
    }
}
