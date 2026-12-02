package top.cnpcysmcompat.compat.ysm;

import com.elfmcys.yesstevemodel.O0o0oOO0OOO0O0OooOooOo0o;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcysmcompat.api.NpcYsmModelData;

import java.util.function.BiConsumer;

@OnlyIn(Dist.CLIENT)
public final class YsmSelectorBridge {
    private static Session session;
    private static Screen selector;

    private YsmSelectorBridge() {
    }

    public static void open(Screen parent, LivingEntity npc, BiConsumer<String, String> selection) {
        session = new Session(parent, npc, selection);
        selector = new O0o0oOO0OOO0O0OooOooOo0o();
        Minecraft.getInstance().setScreen(selector);
    }

    public static boolean hasPendingSelection() {
        return session != null && Minecraft.getInstance().screen == selector;
    }

    public static LivingEntity previewEntity(LivingEntity fallback) {
        return hasPendingSelection() ? session.npc : fallback;
    }

    public static String previewModel(String fallback) {
        if (!hasPendingSelection()) {
            return fallback;
        }
        if (session.npc instanceof EntityNPCInterface npc && npc.display instanceof NpcYsmModelData data) {
            String model = data.cnpc$getYsmModel();
            return model == null ? "" : model;
        }
        return "";
    }

    public static boolean select(String model, String texture) {
        if (!hasPendingSelection()) {
            return false;
        }
        if (model == null || model.isBlank()) {
            return false;
        }
        session.consumer.accept(model, texture);
        return true;
    }

    public static boolean close(Screen screen) {
        if (session == null || selector != screen) {
            return false;
        }
        Screen parent = session.parent;
        session = null;
        selector = null;
        Minecraft.getInstance().setScreen(parent);
        return true;
    }

    private record Session(Screen parent, LivingEntity npc, BiConsumer<String, String> consumer) {
    }
}
