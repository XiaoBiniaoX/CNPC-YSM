package top.cnpcysmcompat;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import top.cnpcysmcompat.compat.preview.NpcYsmClonePreview;
import top.cnpcysmcompat.editor.NpcAppearance;
import top.cnpcysmcompat.editor.NpcAppearanceNetwork;
import top.cnpcysmcompat.editor.NpcAppearanceWand;

@Mod(CnpcYsmCompat.MOD_ID)
public final class CnpcYsmCompat {
    public static final String MOD_ID = "cnpcysmcompat";

    public CnpcYsmCompat() {
        NpcAppearanceWand.register(FMLJavaModLoadingContext.get().getModEventBus());
        NpcAppearance.initialize();
        NpcAppearanceNetwork.register();
        NpcYsmClonePreview.register();
    }
}
