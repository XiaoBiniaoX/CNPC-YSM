package top.cnpcysmcompat.compat.bettercombat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import noppes.npcs.entity.EntityNPCInterface;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/** Read-only access to this NPC's producer-owned attack and full animation applier. */
public final class NpcCombatPose {
    private static final Access API = load();

    private NpcCombatPose() { }

    public static Object attack(LivingEntity entity) {
        if (API == null || !(entity instanceof EntityNPCInterface) || !entity.isAlive()
                || entity.getMainHandItem().isEmpty()) return null;
        try {
            if (!(Boolean) API.applierActive.invoke(API.applier.invoke(null, entity))) return null;
            Object layer = API.base.get(API.attack.get(entity));
            // Combat visualTicks ends before PA's stopTick; keep the producer-owned recovery/fade.
            return (Boolean) API.layerActive.invoke(layer) ? API.animation.invoke(layer) : null;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read CNPC-BetterCombat NPC attack", error);
        }
    }

    public static InteractionHand hand(LivingEntity entity) {
        try {
            boolean mirrored = (Boolean) API.mirrored.invoke(API.mirror.get(API.attack.get(entity)));
            boolean offHand = !API.twoHanded.getBoolean(entity)
                    && (mirrored ^ (entity.getMainArm() == HumanoidArm.LEFT));
            return offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read CNPC-BetterCombat NPC attack hand", error);
        }
    }

    public static String animationName(LivingEntity entity) {
        Object player = attack(entity);
        if (player == null) return "";
        try {
            Object name = ((Map<?, ?>) API.extraData.get(API.data.invoke(player))).get("name");
            return name instanceof String text ? text : "";
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read CNPC-BetterCombat NPC animation name", error);
        }
    }

    public static void sample(LivingEntity entity, HumanoidModel<LivingEntity> model, float partialTick) {
        try {
            Object applier = API.applier.invoke(null, entity);
            API.partial.invoke(applier, partialTick);
            ModelPart[] parts = {model.head, model.body, model.leftArm, model.rightArm, model.leftLeg, model.rightLeg};
            String[] names = {"head", "torso", "leftArm", "rightArm", "leftLeg", "rightLeg"};
            for (int i = 0; i < names.length; i++) API.updatePart.invoke(applier, names[i], parts[i]);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot sample CNPC-BetterCombat NPC pose", error);
        }
    }

    public static void root(LivingEntity entity, PoseStack pose, float partialTick) {
        try {
            API.root.invoke(null, API.applier.invoke(null, entity), pose, partialTick);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot sample CNPC-BetterCombat NPC root", error);
        }
    }

    private static Access load() {
        if (!ModList.get().isLoaded("cnpccombat") || !ModList.get().isLoaded("bettercombat")
                || !ModList.get().isLoaded("playeranimator")) return null;
        try {
            return new Access();
        } catch (ReflectiveOperationException | LinkageError error) {
            LogUtils.getLogger().warn("CNPC-BetterCombat pose sampling API is unavailable", error);
            return null;
        }
    }

    private static final class Access {
        final Field attack, base, mirror, twoHanded, extraData;
        final Method layerActive, animation, mirrored, data, applier, applierActive, partial, updatePart, root;

        Access() throws ReflectiveOperationException {
            Class<?> npc = EntityNPCInterface.class;
            attack = npc.getDeclaredField("cnpc$attackAnimation");
            twoHanded = npc.getDeclaredField("cnpc$twoHandedAttack");
            attack.setAccessible(true);
            twoHanded.setAccessible(true);
            base = attack.getType().getField("base");
            mirror = attack.getType().getField("mirror");
            animation = base.getType().getMethod("getAnimation");
            layerActive = base.getType().getMethod("isActive");
            mirrored = mirror.getType().getMethod("isEnabled");
            Class<?> player = Class.forName("dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer");
            data = player.getMethod("getData");
            extraData = data.getReturnType().getField("extraData");
            Class<?> animator = Class.forName("org.cnpccombat.anim.NpcAnimator");
            applier = animator.getMethod("getAnimation", LivingEntity.class);
            applierActive = applier.getReturnType().getMethod("isActive");
            partial = applier.getReturnType().getMethod("setTickDelta", float.class);
            updatePart = applier.getReturnType().getMethod("updatePart", String.class, ModelPart.class);
            root = animator.getMethod("applyBodyTransform", applier.getReturnType(), PoseStack.class, float.class);
        }
    }
}
