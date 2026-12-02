package top.cnpcysmcompat.mixin.ysm;

import com.elfmcys.yesstevemodel.OO00O0o0OooOOOo00OO00o00;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.cnpcysmcompat.compat.tacz.TaczNpcRenderContext;
import top.cnpcysmcompat.compat.ysm.YsmFacade;

/** Keep native clip selection aligned with the same NPC's weapon-animation producer. */
@Mixin(targets = "com.elfmcys.yesstevemodel.ooOoOo0o0OO0ooOO00Oo0ooO", remap = false)
public abstract class YsmTaczAimingMixin {
    @Redirect(method = {
            "Oo0Oo0o00O00Oo0OOoOOoooo(Lcom/elfmcys/yesstevemodel/OO00O0o0OooOOOo00OO00o00;Lnet/minecraft/world/item/ItemStack;)Lcom/elfmcys/yesstevemodel/O0oOo0OoO0O0o0000o0O00o0;",
            "o0OOooo0o0OO00OoOOOo0o0O(Lcom/elfmcys/yesstevemodel/OO00O0o0OooOOOo00OO00o00;Lnet/minecraft/world/item/ItemStack;)Lcom/elfmcys/yesstevemodel/O0oOo0OoO0O0o0000o0O00o0;"
    }, at = @At(value = "INVOKE", target = "Lcom/tacz/guns/api/entity/IGunOperator;getSynAimingProgress()F"), remap = false)
    private static float cnpcysm$npcAiming(@Coerce Object operator, OO00O0o0OooOOOo00OO00o00<?> event,
                                          ItemStack weapon) {
        return YsmFacade.gunAimingProgress(event.o0OOooo0o0OO00OoOOOo0o0O(),
                TaczNpcRenderContext.aimingProgress(operator));
    }
}
