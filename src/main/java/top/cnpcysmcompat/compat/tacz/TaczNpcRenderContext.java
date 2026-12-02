package top.cnpcysmcompat.compat.tacz;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Supplies TACZ's vanilla held-item-layer context while YSM renders an NPC's gun. */
public final class TaczNpcRenderContext {
    private static final Field CURRENT_ENTITY = findCurrentEntity();
    private static final Method AIMING_PROGRESS = findAimingProgress();

    private TaczNpcRenderContext() { }

    public static float aimingProgress(Object operator) {
        try {
            return (Float) AIMING_PROGRESS.invoke(operator);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read TACZ aiming progress", error);
        }
    }

    private static Method findAimingProgress() {
        if (!ModList.get().isLoaded("tacz")) return null;
        try {
            return Class.forName("com.tacz.guns.api.entity.IGunOperator").getMethod("getSynAimingProgress");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot access TACZ aiming progress", error);
        }
    }

    public static void render(LivingEntity entity, Runnable render) {
        if (CURRENT_ENTITY == null) {
            render.run();
            return;
        }
        try {
            Object previous = CURRENT_ENTITY.get(null);
            CURRENT_ENTITY.set(null, entity);
            try {
                render.run();
            } finally {
                CURRENT_ENTITY.set(null, previous);
            }
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Cannot bracket TACZ NPC muzzle context", error);
        }
    }

    private static Field findCurrentEntity() {
        if (!ModList.get().isLoaded("tacz")) return null;
        try {
            return Class.forName("com.tacz.guns.client.particle.ThirdPersonMuzzleParticleManager")
                    .getField("currentEntity");
        } catch (ClassNotFoundException | NoSuchFieldException olderTacz) {
            return null;
        }
    }
}
