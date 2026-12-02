package top.cnpcysmcompat.mixin.ysm;

import com.elfmcys.yesstevemodel.O0Oooo00oOo00O00OoOOOooO;
import com.elfmcys.yesstevemodel.OO00O0o0OooOOOo00OO00o00;
import com.elfmcys.yesstevemodel.o0000OoOooO0oo0o0oooo0Oo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcysmcompat.compat.ysm.YsmFacade;

@Mixin(targets = "com.elfmcys.yesstevemodel.oO00oooOoOo0O0oOo000o0Oo", remap = false)
public abstract class YsmControllerSampleMixin {
    @Shadow @Final private String Oo0Oo0o00O00Oo0OOoOOoooo;
    @Shadow @Final private o0000OoOooO0oo0o0oooo0Oo<?> o0OOooo0o0OO00OoOOOo0o0O;

    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lcom/elfmcys/yesstevemodel/OO00O0o0OooOOOo00OO00o00;Lcom/elfmcys/yesstevemodel/O0Oooo00oOo00O00OoOOOooO;Z)V",
            at = @At("HEAD"), remap = false)
    private void cnpcysm$begin(OO00O0o0OooOOOo00OO00o00<?> event,
            O0Oooo00oOo00O00OoOOOooO<?> evaluator, boolean update, CallbackInfo ci) {
        YsmFacade.controllerSample(this.o0OOooo0o0OO00OoOOOo0o0O, this.Oo0Oo0o00O00Oo0OOoOOoooo);
    }

    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lcom/elfmcys/yesstevemodel/OO00O0o0OooOOOo00OO00o00;Lcom/elfmcys/yesstevemodel/O0Oooo00oOo00O00OoOOOooO;Z)V",
            at = @At("RETURN"), remap = false)
    private void cnpcysm$end(OO00O0o0OooOOOo00OO00o00<?> event,
            O0Oooo00oOo00O00OoOOOooO<?> evaluator, boolean update, CallbackInfo ci) {
        YsmFacade.controllerSample(this.o0OOooo0o0OO00OoOOOo0o0O, null);
    }
}
