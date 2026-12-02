package top.cnpcysmcompat.editor;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcysmcompat.CnpcYsmCompat;

public final class NpcAppearanceWand extends Item {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CnpcYsmCompat.MOD_ID);
    public static final RegistryObject<Item> WAND = ITEMS.register("npc_ysm_appearance_wand", NpcAppearanceWand::new);
    public static final int COLOR = 9127187;

    private NpcAppearanceWand() {
        super(new Item.Properties().stacksTo(1));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        bus.addListener(NpcAppearanceWand::creativeTab);
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().location().toString().equals("customnpcs:cnpcs")) event.accept(WAND);
    }

    public static boolean isHeldBy(Player player) {
        return player.getMainHandItem().is(WAND.get()) || player.getOffhandItem().is(WAND.get());
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof EntityNPCInterface npc)) return InteractionResult.PASS;
        if (player instanceof ServerPlayer serverPlayer) NpcAppearance.open(serverPlayer, npc);
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
}
