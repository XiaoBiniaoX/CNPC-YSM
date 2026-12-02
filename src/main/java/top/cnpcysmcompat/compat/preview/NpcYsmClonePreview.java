package top.cnpcysmcompat.compat.preview;

import java.io.File;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import top.cnpcplus.api.preview.ClonePreviewApi;
import top.cnpcysmcompat.CnpcYsmCompat;
import top.cnpcysmcompat.editor.NpcAppearance;

/** Visual-only export; safe on the server thread and the clone-preview IO worker. */
public final class NpcYsmClonePreview {
    public static final ResourceLocation ID = new ResourceLocation(CnpcYsmCompat.MOD_ID, "ysm");

    private NpcYsmClonePreview() {}

    public static void register() {
        ClonePreviewApi.register(ID, NpcYsmClonePreview::snapshot);
    }

    private static CompoundTag snapshot(CompoundTag savedNpc, File worldDirectory) throws IOException {
        String model = savedNpc.getString("CnpcYsmModel");
        if (model.isBlank() || model.length() > 256) return null;
        CompoundTag visual = new CompoundTag();
        visual.putString("Model", model);
        String texture = savedNpc.getString("CnpcYsmTexture");
        if (!texture.isBlank() && texture.length() <= 256) visual.putString("Texture", texture);

        CompoundTag source = savedNpc;
        if (!source.contains(NpcAppearance.ROOT_KEY) && worldDirectory != null) {
            source = savedNpc.copy();
            NpcAppearance.STORE.readPreview(source, worldDirectory);
        }
        CompoundTag appearance = source.getCompound(NpcAppearance.ROOT_KEY);
        if (model.equals(appearance.getString("Model"))) {
            CompoundTag values = new CompoundTag();
            CompoundTag savedValues = appearance.getCompound("Values");
            for (String key : savedValues.getAllKeys()) {
                if (values.size() >= 256) break;
                if (!NpcAppearance.isVariableKey(key) || !savedValues.contains(key, Tag.TAG_ANY_NUMERIC)) continue;
                double value = savedValues.getDouble(key);
                if (Double.isFinite(value) && Math.abs(value) <= 1_000_000) values.putDouble(key, value);
            }
            CompoundTag configuration = new CompoundTag();
            configuration.putString("Model", model);
            configuration.put("Values", values);
            visual.put("Appearance", configuration);
        }
        return visual;
    }
}
