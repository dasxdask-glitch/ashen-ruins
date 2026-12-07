package com.ashenruins;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.*;

@Mod(AshenRuins.ID)
public final class AshenRuins {
    public static final String ID = "ashenruins";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ID);
    public static final DeferredHolder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> ALTAR = BLOCKS.register("sovereign_altar",
        () -> new net.minecraft.world.level.block.Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN).strength(-1.0F, 3600000.0F).lightLevel(state -> 12)));
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);
    public static final DeferredHolder<EntityType<?>, EntityType<Sovereign>> SOVEREIGN = ENTITIES.register("ashen_sovereign",
            () -> EntityType.Builder.<Sovereign>of(Sovereign::new, MobCategory.MONSTER)
                    .sized(2.5F, 4.5F).eyeHeight(3.9F).fireImmune().clientTrackingRange(12)
                    .updateInterval(1).build(ID + ":ashen_sovereign"));
    public static final DeferredHolder<Item, Item> SEAL = ITEMS.register("ashen_seal", () -> new AshenSeal(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> HEART = ITEMS.register("sovereign_heart", () -> new SovereignHeart(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item, Item> SPEAR = ITEMS.register("sovereign_spear", () -> new SovereignSpear(new Item.Properties().rarity(Rarity.EPIC).fireResistant().attributes(SovereignSpear.attributes())));
    public static final DeferredHolder<Item, Item> EGG = ITEMS.register("ashen_sovereign_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(SOVEREIGN, 0x29232D, 0xFF992D, new Item.Properties()));
    public AshenRuins(IEventBus bus) {
        BLOCKS.register(bus); ENTITIES.register(bus); ITEMS.register(bus);
        bus.addListener(this::attributes); bus.addListener(this::creative);
    }
    private void attributes(EntityAttributeCreationEvent event) { event.put(SOVEREIGN.get(), Sovereign.attributes().build()); }
    private void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) { event.accept(SEAL.get()); event.accept(HEART.get()); }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) event.accept(SPEAR.get());
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) event.accept(EGG.get());
    }
}
