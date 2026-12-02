package top.cnpcysmcompat.compat.ysm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;
import java.util.WeakHashMap;

@OnlyIn(Dist.CLIENT)
final class YsmBridge {
    private static final Map<LivingEntity, YsmNpcAnimatable> ANIMATABLES = new WeakHashMap<>();
    private static final Map<LivingEntity, YsmNpcAnimatable> PREVIEW_ANIMATABLES = new WeakHashMap<>();
    private static YsmNpcRenderer renderer;

    private YsmBridge() {
    }

    static boolean render(LivingEntity npc, String model, String texture, float partialTick,
                          PoseStack poseStack, MultiBufferSource buffers, int light) {
        try {
            // GUI previews change the entity's yaw and use their own partial tick. Keep
            // their animation/physics history separate from the same NPC in the world.
            Map<LivingEntity, YsmNpcAnimatable> animatables = YsmFacade.isPreview()
                    ? PREVIEW_ANIMATABLES : ANIMATABLES;
            YsmNpcAnimatable animatable = animatables.get(npc);
            if (animatable != null && !animatable.isBoundTo(npc)) {
                // Entity equality/hashCode use the numeric ID, so a replacement object can
                // otherwise retrieve an animatable that still holds the old entity.
                animatables.remove(npc);
                animatable = null;
            }
            if (animatable == null) {
                animatable = new YsmNpcAnimatable(npc);
                animatables.put(npc, animatable);
            }
            if (!animatable.bindModel(model, texture)) {
                return false;
            }
            YsmNpcRenderer currentRenderer = renderer();
            if (currentRenderer == null) {
                return false;
            }
            currentRenderer.renderNpc(animatable, npc, partialTick, poseStack, buffers, light);
            return true;
        } catch (RuntimeException | LinkageError error) {
            return false;
        }
    }

    static void releasePreview(LivingEntity npc) {
        YsmNpcAnimatable animatable = PREVIEW_ANIMATABLES.get(npc);
        if (animatable != null && animatable.isBoundTo(npc)) {
            animatable.weaponPose.restore();
            PREVIEW_ANIMATABLES.remove(npc);
        }
    }

    private static YsmNpcRenderer renderer() {
        if (renderer != null) {
            return renderer;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }
        renderer = new YsmNpcRenderer(new EntityRendererProvider.Context(
                minecraft.getEntityRenderDispatcher(), minecraft.getItemRenderer(),
                minecraft.getBlockRenderer(), minecraft.getEntityRenderDispatcher().getItemInHandRenderer(),
                minecraft.getResourceManager(), minecraft.getEntityModels(), minecraft.font));
        return renderer;
    }
}
