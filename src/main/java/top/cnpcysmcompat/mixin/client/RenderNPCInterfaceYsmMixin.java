package top.cnpcysmcompat.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import noppes.npcs.client.renderer.RenderNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcysmcompat.api.NpcYsmModelData;
import top.cnpcysmcompat.compat.ysm.YsmFacade;

@Mixin(RenderNPCInterface.class)
@OnlyIn(Dist.CLIENT)
public abstract class RenderNPCInterfaceYsmMixin {
    @Shadow(remap = false) public static EntityNPCInterface currentNpc;

    @Inject(method = "render", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;"
                    + "render(Lnet/minecraft/world/entity/LivingEntity;FF"
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V"),
            cancellable = true)
    private void cnpc$renderYsmModel(EntityNPCInterface npc, float entityYaw, float partialTick,
                                    PoseStack poseStack, MultiBufferSource buffers, int light,
                                    CallbackInfo ci) {
        if (!YsmFacade.isAvailable() || !(npc.display instanceof NpcYsmModelData data)) {
            return;
        }
        String model = data.cnpc$getYsmModel();
        if (model == null || !YsmFacade.render(npc, model, data.cnpc$getYsmTexture(),
                partialTick, poseStack, buffers, light)) {
            return;
        }

        currentNpc = null;
        if (!YsmFacade.isPreview()) {
            ((RenderNPCInterface<EntityNPCInterface, ?>) (Object) this)
                    .renderNameTag(npc, npc.getDisplayName(), poseStack, buffers, light);
        }
        ci.cancel();
    }
}
