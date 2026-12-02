package top.cnpcysmcompat.mixin.ysm;

import com.elfmcys.yesstevemodel.oo0oOO0000o0Ooooo0OoOo0O;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcysmcompat.compat.ysm.YsmFacade;

@Mixin(targets = "com.elfmcys.yesstevemodel.oo0OOOO0oOoo0o00OOOOOooO", remap = false)
public abstract class YsmBetterCombatQueryMixin {
    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lcom/elfmcys/yesstevemodel/oo0oOO0000o0Ooooo0OoOo0O;)Ljava/lang/String;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void cnpcysm$npcAttack(oo0oOO0000o0Ooooo0OoOo0O<?> context,
            CallbackInfoReturnable<String> cir) {
        String name = YsmFacade.combatAnimation(context.o0OOooo0o0OO00OoOOOo0o0O());
        if (name != null) cir.setReturnValue(name);
    }
}
