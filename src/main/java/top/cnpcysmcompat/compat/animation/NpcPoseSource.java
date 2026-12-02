package top.cnpcysmcompat.compat.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcysmcompat.compat.bettercombat.NpcCombatPose;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.function.Consumer;

/** Reads existing NPC processors; never owns or advances an animation. */
public final class NpcPoseSource {
    public enum Action { NONE, HOLD, FIRE, RELOAD, MELEE, BLADE, COMBAT }

    private static final Access API = load();
    private final HumanoidModel<LivingEntity> model = new HumanoidModel<>(LayerDefinition.create(
            HumanoidModel.createMesh(CubeDeformation.NONE, 0), 64, 64).bakeRoot());

    public HumanoidModel<LivingEntity> model() {
        return this.model;
    }

    public static float gunAimingProgress(LivingEntity entity, float nativeProgress) {
        if (API == null || !(entity instanceof EntityNPCInterface npc)) return nativeProgress;
        try {
            if (!(Boolean) API.gunPose.invoke(null, npc)) return nativeProgress;
            Object animation = ((Map<?, ?>) API.animations.get(null)).get(npc);
            return API.aiming.getBoolean(animation) ? Math.max(nativeProgress, 1.0F) : 0.0F;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read CNPC-Gun NPC aiming state", error);
        }
    }

    public Action action(LivingEntity entity) {
        Action gun = gunAction(entity);
        return gun != Action.NONE ? gun : NpcCombatPose.attack(entity) != null ? Action.COMBAT : Action.NONE;
    }

    private Action gunAction(LivingEntity entity) {
        if (API == null || !(entity instanceof EntityNPCInterface npc) || !npc.isAlive()
                || npc.getMainHandItem().isEmpty()) return Action.NONE;
        try {
            Object animation = ((Map<?, ?>) API.animations.get(null)).get(npc);
            if (animation == null || !((Boolean) API.active.invoke(API.processor.get(animation)))) return Action.NONE;
            String domain = (String) API.domain.get(animation);
            if (domain.equals("SLASHBLADE")) return Action.BLADE;
            if (!domain.equals("GUN") || (Boolean) API.idleGun.invoke(null, npc)) return Action.NONE;
            if (API.age.getInt(animation) < API.duration.getInt(animation) + 4) {
                return switch ((String) API.pose.get(animation)) {
                    case "FIRE" -> Action.FIRE;
                    case "RELOAD" -> Action.RELOAD;
                    case "MELEE" -> Action.MELEE;
                    default -> Action.HOLD;
                };
            }
            return Action.HOLD;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read CNPC-Gun NPC action", error);
        }
    }

    public void sample(LivingEntity entity, float partialTick, Consumer<HumanoidModel<LivingEntity>> consumer) {
        if (action(entity) == Action.COMBAT) {
            NpcCombatPose.sample(entity, this.model, partialTick);
            consumer.accept(this.model);
            return;
        }
        if (API == null || !(entity instanceof EntityNPCInterface)) return;
        try {
            API.apply.invoke(null, entity, this.model, partialTick);
            consumer.accept(this.model);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot sample CNPC-Gun NPC pose", error);
        } finally {
            if (API != null) {
                try {
                    API.restore.invoke(null, this.model);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Cannot restore NPC pose scratch model", error);
                }
            }
        }
    }

    public void root(LivingEntity entity, PoseStack pose, float partialTick) {
        if (action(entity) == Action.COMBAT) {
            NpcCombatPose.root(entity, pose, partialTick);
            return;
        }
        if (API == null || !(entity instanceof EntityNPCInterface)) return;
        try {
            API.root.invoke(null, entity, pose, partialTick);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot sample CNPC-Gun NPC root", error);
        }
    }

    private static Access load() {
        if (!ModList.get().isLoaded("cnpcgun")) return null;
        try {
            return new Access();
        } catch (ReflectiveOperationException | LinkageError error) {
            LogUtils.getLogger().warn("CNPC-Gun pose sampling API is unavailable", error);
            return null;
        }
    }

    private static final class Access {
        final Method apply, restore, root, idleGun, gunPose, active;
        final Field animations, processor, domain, pose, age, duration, aiming;

        Access() throws ReflectiveOperationException {
            Class<?> api = Class.forName("bincnpc.gun.client.animation.NpcAnimations");
            apply = api.getMethod("apply", EntityNPCInterface.class, HumanoidModel.class, float.class);
            restore = api.getMethod("restore", Model.class);
            root = api.getMethod("root", EntityNPCInterface.class, PoseStack.class, float.class);
            idleGun = api.getMethod("idleGun", EntityNPCInterface.class);
            gunPose = api.getMethod("gunPose", EntityNPCInterface.class);
            animations = api.getDeclaredField("ANIMATIONS");
            animations.setAccessible(true);
            Class<?> animation = Class.forName(api.getName() + "$WeaponAnimation");
            processor = animation.getDeclaredField("processor");
            domain = animation.getDeclaredField("domain");
            pose = animation.getDeclaredField("pose");
            age = animation.getDeclaredField("age");
            duration = animation.getDeclaredField("duration");
            aiming = animation.getDeclaredField("aiming");
            for (Field field : new Field[]{processor, domain, pose, age, duration, aiming}) field.setAccessible(true);
            active = processor.getType().getMethod("isActive");
        }
    }
}
