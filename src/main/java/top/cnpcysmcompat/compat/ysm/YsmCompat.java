package top.cnpcysmcompat.compat.ysm;

import net.minecraftforge.fml.ModList;

public final class YsmCompat {
    public static final String MOD_ID = "yes_steve_model";

    private YsmCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }
}
