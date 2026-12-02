package top.cnpcysmcompat.compat.pathfinding;

import com.mojang.logging.LogUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import noppes.npcs.entity.EntityNPCInterface;

import java.lang.reflect.Method;

/** Optional, read-only access to CNPCpathfinding's active surface frame. */
public final class NpcSurfaceAttachment {
    private static final Method SUPPORT_NORMAL = load();

    private NpcSurfaceAttachment() { }

    public static Direction supportNormal(LivingEntity entity) {
        if (SUPPORT_NORMAL == null || !(entity instanceof EntityNPCInterface)) return null;
        try {
            return (Direction) SUPPORT_NORMAL.invoke(null, entity);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read CNPCpathfinding surface attachment", error);
        }
    }

    private static Method load() {
        if (!ModList.get().isLoaded("npcpathfindinglegacy")) return null;
        try {
            return Class.forName("top.npcpathfindinglegacy.api.AttachmentApi")
                    .getMethod("getSupportNormal", EntityNPCInterface.class);
        } catch (ReflectiveOperationException | LinkageError error) {
            LogUtils.getLogger().warn("CNPCpathfinding surface attachment API is unavailable", error);
            return null;
        }
    }
}
