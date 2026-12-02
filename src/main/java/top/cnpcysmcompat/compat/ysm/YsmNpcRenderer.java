package top.cnpcysmcompat.compat.ysm;

import com.elfmcys.yesstevemodel.OO00ooOOoOo0ooOoo0oO0ooo;
import com.elfmcys.yesstevemodel.OOO0O0O0oo0ooooo00oOOOO0;
import com.elfmcys.yesstevemodel.OOOO0O0O000O000000oOOO0o;
import com.elfmcys.yesstevemodel.OOoo0o0oO000ooO0Oo00OoOo;
import com.elfmcys.yesstevemodel.O0O0O000oOo00ooooO0O0o0o;
import com.elfmcys.yesstevemodel.OoO00Oo00Ooo0OoOoo00o000;
import com.elfmcys.yesstevemodel.o000OO00oooOo00000ooo0Oo;
import com.elfmcys.yesstevemodel.oOOoOOOo00OOO00OoOOoo000;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@OnlyIn(Dist.CLIENT)
final class YsmNpcRenderer extends OOoo0o0oO000ooO0Oo00OoOo<LivingEntity, YsmNpcAnimatable> {
    private final ItemInHandRenderer itemInHandRenderer;
    private ResourceLocation currentTexture;
    private YsmNpcAnimatable currentAnimatable;

    YsmNpcRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemInHandRenderer = context.getItemInHandRenderer();
    }

    void renderNpc(YsmNpcAnimatable animatable, LivingEntity entity, float partialTick, PoseStack poseStack,
                   MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        boolean wasFirstPerson = OoO00Oo00Ooo0OoOoo00o000.O00OOOooOoooOoo0o0o0oO0O();
        float bodyYaw = entity.yBodyRot;
        float oldBodyYaw = entity.yBodyRotO;
        float yaw = entity.getYRot();
        float oldYaw = entity.yRotO;
        float pitch = entity.getXRot();
        float oldPitch = entity.xRotO;
        float headYaw = entity.yHeadRot;
        float oldHeadYaw = entity.yHeadRotO;
        Pose pose = entity.getPose();
        Vec3 motion = entity.getDeltaMovement();
        OoO00Oo00Ooo0OoOoo00o000.O00OOOooOoooOoo0o0o0oO0O(false);
        try {
            // Remote NPC motion retains knockback; YSM needs the actual horizontal displacement.
            entity.setDeltaMovement(entity.getX() - entity.xo, motion.y, entity.getZ() - entity.zo);
            if (YsmFacade.isPreview()) {
                // GUI angles are already cursor-adjusted; world old angles would drive false physics motion.
                entity.yBodyRotO = bodyYaw;
                entity.yRotO = yaw;
                entity.xRotO = pitch;
                entity.yHeadRotO = headYaw;
            }
            applyDeathRotation(entity, poseStack, partialTick);
            animatable.setPartialTick(partialTick);
            this.currentTexture = animatable.b_();
            this.currentAnimatable = animatable;
            this.Oo0Oo0o00O00Oo0OOoOOoooo(animatable, this.currentTexture, 0.0F, partialTick,
                    poseStack, buffers, light);
        } finally {
            this.currentAnimatable = null;
            entity.setDeltaMovement(motion);
            entity.yBodyRot = bodyYaw;
            entity.yBodyRotO = oldBodyYaw;
            entity.setYRot(yaw);
            entity.yRotO = oldYaw;
            entity.setXRot(pitch);
            entity.xRotO = oldPitch;
            entity.yHeadRot = headYaw;
            entity.yHeadRotO = oldHeadYaw;
            entity.setPose(pose);
            OoO00Oo00Ooo0OoOoo00o000.O00OOOooOoooOoo0o0o0oO0O(wasFirstPerson);
            poseStack.popPose();
        }
    }

    @Override
    public void Oo0Oo0o00O00Oo0OOoOOoooo(
            YsmNpcAnimatable animatable, float partialTick, PoseStack poseStack,
            MultiBufferSource buffers, int light,
            com.elfmcys.yesstevemodel.OO00O0o0OooOOOo00OO00o00<?> event,
            com.elfmcys.yesstevemodel.O00OoOOOOoOOOO0OOOoO0ooO modelData) {
        top.cnpcysmcompat.compat.tacz.TaczNpcRenderContext.render(animatable.OO00OOOOo0Ooo0oo0o0Oo0OO(),
                () -> this.renderHeldItems(animatable, partialTick, poseStack, buffers, light));
    }

    private void renderHeldItems(YsmNpcAnimatable animatable, float partialTick,
                                 PoseStack poseStack, MultiBufferSource buffers, int light) {
        OOOO0O0O000O000000oOOO0o model = animatable.OOOoOO000000o0o0oOooo0o0();
        LivingEntity entity = animatable.OO00OOOOo0Ooo0oo0o0Oo0OO();
        if (model == null || entity == null) {
            return;
        }

        ItemStack mainHand = entity.getMainHandItem();
        ItemStack offhand = entity.getOffhandItem();
        if (mainHand.isEmpty() && offhand.isEmpty()) {
            return;
        }

        poseStack.pushPose();
        try {
            if (!model.oo0OoO00oOoo000O0000o0oo().isEmpty()) {
                if (oOOoOOOo00OOO00OoOOoo000.Oo0Oo0o00O00Oo0OOoOOoooo(mainHand)) {
                    OO00ooOOoOo0ooOoo0oO0ooo.Oo0Oo0o00O00Oo0OOoOOoooo(
                            entity, model, poseStack, buffers, light, mainHand, partialTick);
                } else {
                    renderItem(model, entity, mainHand, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                            HumanoidArm.RIGHT, poseStack, buffers, light);
                }
            }
            if (!model.OOOOo0O0oO0OOo0O0O0Oo0O0().isEmpty()) {
                if (oOOoOOOo00OOO00OoOOoo000.Oo0Oo0o00O00Oo0OOoOOoooo(offhand)) {
                    OO00ooOOoOo0ooOoo0oO0ooo.Oo0Oo0o00O00Oo0OOoOOoooo(
                            model, poseStack, buffers, light, offhand);
                } else {
                    renderItem(model, entity, offhand, ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
                            HumanoidArm.LEFT, poseStack, buffers, light);
                }
            }
        } finally {
            poseStack.popPose();
        }

        OOO0O0O0oo0ooooo00oOOOO0.Oo0Oo0o00O00Oo0OOoOOoooo(
                offhand, model, entity, poseStack, light, partialTick);
        O0O0O000oOo00ooooO0O0o0o.Oo0Oo0o00O00Oo0OOoOOoooo(
                offhand, model, entity, poseStack, light, partialTick);
    }

    private void renderItem(OOOO0O0O000O000000oOOO0o model, LivingEntity entity,
                            ItemStack stack, ItemDisplayContext displayContext, HumanoidArm arm,
                            PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (stack.isEmpty()) {
            return;
        }
        boolean isLeft = arm == HumanoidArm.LEFT;
        List<com.elfmcys.yesstevemodel.Oo0o00oOOo0OO000000O0oO0> bones = isLeft
                ? model.OOOOo0O0oO0OOo0O0O0Oo0O0()
                : model.oo0OoO00oOoo000O0000o0oo();

        poseStack.pushPose();
        try {
            if (!o000OO00oooOo00000ooo0Oo.Oo0Oo0o00O00Oo0OOoOOoooo(poseStack, bones)) {
                poseStack.translate(0.0D, -0.0625D, -0.1D);
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                this.itemInHandRenderer.renderItem(entity, stack, displayContext, isLeft,
                        poseStack, buffers, light);
            }
        } finally {
            poseStack.popPose();
        }

        List<List<com.elfmcys.yesstevemodel.Oo0o00oOOo0OO000000O0oO0>> chains = isLeft
                ? model.Ooooo0oooO0oooOOOoO0000O()
                : model.oooooooOOoOOoO00OooOo00O();
        for (List<com.elfmcys.yesstevemodel.Oo0o00oOOo0OO000000O0oO0> chain : chains) {
            poseStack.pushPose();
            try {
                if (!o000OO00oooOo00000ooo0Oo.Oo0Oo0o00O00Oo0OOoOOoooo(poseStack, chain)) {
                    poseStack.translate(0.0D, -0.0625D, -0.1D);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                    this.itemInHandRenderer.renderItem(entity, stack, displayContext, isLeft,
                            poseStack, buffers, light);
                }
            } finally {
                poseStack.popPose();
            }
        }
    }

    private static void applyDeathRotation(LivingEntity entity, PoseStack poseStack, float partialTick) {
        if (entity.deathTime <= 0) {
            return;
        }
        float progress = ((float) entity.deathTime + partialTick - 1.0F) / 20.0F * 1.6F;
        progress = Math.min(Mth.sqrt(progress), 1.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(progress * 90.0F));
    }

    @Override
    protected void setupRotations(LivingEntity entity, PoseStack poseStack, float age, float yaw, float partialTick) {
        super.m_7523_(entity, poseStack, age, yaw, partialTick);
        if (this.currentAnimatable != null) this.currentAnimatable.weaponPose.root(this.currentAnimatable, poseStack, partialTick);
    }

    @Override
    public boolean shouldShowName(@NotNull LivingEntity entity) {
        return !YsmFacade.isPreview() && super.m_6512_(entity);
    }

    @Override
    @NotNull
    public ResourceLocation getTextureLocation(@NotNull LivingEntity entity) {
        return this.currentTexture == null ? ResourceLocation.withDefaultNamespace("textures/misc/unknown.png")
                : this.currentTexture;
    }
}
