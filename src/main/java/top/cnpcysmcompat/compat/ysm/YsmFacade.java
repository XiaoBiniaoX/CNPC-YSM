package top.cnpcysmcompat.compat.ysm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.function.BiConsumer;

@OnlyIn(Dist.CLIENT)
public final class YsmFacade {
    public static float gunAimingProgress(Object animatable, float nativeProgress) {
        return animatable instanceof YsmNpcAnimatable npc
                ? top.cnpcysmcompat.compat.animation.NpcPoseSource.gunAimingProgress(
                        npc.OO00OOOOo0Ooo0oo0o0Oo0OO(), nativeProgress)
                : nativeProgress;
    }

    private static boolean preview;

    private YsmFacade() {
    }

    public static boolean isAvailable() {
        return YsmCompat.isLoaded();
    }

    public static boolean isPreview() {
        return preview;
    }

    public static void recordAnimationRequest(Object animatable, String clip) {
        if (animatable instanceof YsmNpcAnimatable npc) npc.weaponPose.requested(npc, clip);
    }

    public static void controllerSample(Object animatable, String controller) {
        if (animatable instanceof YsmNpcAnimatable npc) npc.weaponPose.controllerSample(controller);
    }

    public static void recordPlayback(Object animatable, Object playback, float time) {
        if (animatable instanceof YsmNpcAnimatable npc) npc.weaponPose.playback(npc,
                (com.elfmcys.yesstevemodel.OOOO0o0oo0o000oOOooOoOo0) playback, time);
    }

    /** null means the original player query must run unchanged. */
    public static String combatAnimation(Object animatable) {
        return animatable instanceof YsmNpcAnimatable npc ? npc.weaponPose.combatAnimation(npc) : null;
    }

    public static void renderPreview(Runnable render) {
        boolean previous = preview;
        preview = true;
        try {
            render.run();
        } finally {
            preview = previous;
        }
    }

    public static void releasePreview(LivingEntity npc) {
        YsmBridge.releasePreview(npc);
    }

    public static void openSelector(Screen parent, LivingEntity npc, BiConsumer<String, String> selection) {
        YsmSelectorBridge.open(parent, npc, selection);
    }

    public static boolean render(LivingEntity npc, String model, String texture, float partialTick,
                                 PoseStack poseStack, MultiBufferSource buffers, int light) {
        return YsmBridge.render(npc, model, texture, partialTick, poseStack, buffers, light);
    }
}
