package top.cnpcysmcompat.compat.preview.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import top.cnpcplus.api.preview.ClientClonePreviewApi;
import top.cnpcysmcompat.CnpcYsmCompat;
import top.cnpcysmcompat.api.NpcYsmAppearanceData;
import top.cnpcysmcompat.api.NpcYsmModelData;
import top.cnpcysmcompat.compat.preview.NpcYsmClonePreview;
import top.cnpcysmcompat.compat.ysm.YsmCompat;
import top.cnpcysmcompat.compat.ysm.YsmFacade;

@Mod.EventBusSubscriber(modid = CnpcYsmCompat.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class NpcYsmClonePreviewClient {
    private NpcYsmClonePreviewClient() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            if (!YsmCompat.isLoaded()) return;
            // Dynamic previews retry the existing asynchronous YSM binding until resources are ready.
            ClientClonePreviewApi.register(NpcYsmClonePreview.ID, (npc, visual) -> {
                var display = (NpcYsmModelData) npc.display;
                display.cnpc$setYsmModel(visual.getString("Model"), visual.getString("Texture"));
                if (display.cnpc$getYsmModel() == null) return null;
                ((NpcYsmAppearanceData) npc).cnpc$setYsmAppearance(visual.getCompound("Appearance"));
                return new ClientClonePreviewApi.Renderer() {
                    @Override public boolean render(ClientClonePreviewApi.View view) {
                        boolean[] rendered = {false};
                        YsmFacade.renderPreview(() -> rendered[0] = view.renderNative(npc));
                        return rendered[0];
                    }

                    @Override public void close() {
                        YsmFacade.releasePreview(npc);
                    }
                };
            });
        });
    }
}
