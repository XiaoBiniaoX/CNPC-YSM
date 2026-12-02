package top.cnpcysmcompat.mixin.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import noppes.npcs.client.gui.model.GuiCreationEntities;
import noppes.npcs.client.gui.model.GuiCreationScreenInterface;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcysmcompat.api.NpcYsmModelData;
import top.cnpcysmcompat.compat.ysm.YsmFacade;

@Mixin(value = GuiCreationEntities.class, priority = 1001)
@OnlyIn(Dist.CLIENT)
public abstract class GuiCreationEntitiesYsmMixin extends GuiCreationScreenInterface {
    private static final int CNPC$BUTTON_ID = 732;
    private static final int CNPC$UNLOAD_BUTTON_ID = 733;

    private GuiCreationEntitiesYsmMixin() {
        super(null);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void cnpc$setYsmEditorHeight(EntityNPCInterface npc, CallbackInfo ci) {
        if (YsmFacade.isAvailable()) {
            this.imageHeight = 292;
        }
    }

    @Inject(method = "m_7856_()V", at = @At("TAIL"), remap = false)
    private void cnpc$addYsmSelectorButton(CallbackInfo ci) {
        if (!YsmFacade.isAvailable() || !(this.npc.display instanceof NpcYsmModelData data)) {
            return;
        }
        String currentModel = data.cnpc$getYsmModel();
        String buttonText = currentModel == null
                ? "cnpcysmcompat.gui.select_model"
                : currentModel;
        this.addButton(new GuiButtonNop(this, CNPC$BUTTON_ID,
                this.guiLeft + this.xOffset + 142, this.guiTop + 235, 130, 20,
                buttonText, button -> YsmFacade.openSelector((Screen) (Object) this, this.npc,
                        (model, texture) -> {
                    data.cnpc$setYsmModel(model, texture);
                    ((GuiButtonNop) button).setDisplayText(model);
                    this.getButton(CNPC$UNLOAD_BUTTON_ID).active = true;
                })));
        GuiButtonNop unloadButton = new GuiButtonNop(this, CNPC$UNLOAD_BUTTON_ID,
                this.guiLeft + this.xOffset + 142, this.guiTop + 257, 130, 20,
                "cnpcysmcompat.gui.unload_model", button -> {
            data.cnpc$setYsmModel(null, null);
            this.getButton(CNPC$BUTTON_ID).setDisplayText("cnpcysmcompat.gui.select_model");
            ((GuiButtonNop) button).active = false;
        });
        unloadButton.active = currentModel != null && !currentModel.isBlank();
        this.addButton(unloadButton);
    }
}
