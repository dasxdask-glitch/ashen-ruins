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
    public static final DeferredHolder<net.minecraft.world.level.block.Block,net.minecraft.world.level.block.Block> ARENA_GATE=BLOCKS.register("arena_gate",()->new net.minecraft.world.level.block.Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS).strength(-1F,3600000F)));
    private static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,ID);
    public static final java.util.Map<String,DeferredHolder<net.minecraft.sounds.SoundEvent,net.minecraft.sounds.SoundEvent>> VOICE=new java.util.HashMap<>();
    static {
        for(String name:new String[]{"entrance","wave1","wave2","wave3","wave4","wave5","leap","phase2","phase3","laststand","defeat","cheer1","cheer2","cheer3"}){
            VOICE.put(name,SOUNDS.register("voice_"+name,()->net.minecraft.sounds.SoundEvent.createVariableRangeEvent(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ID,"voice_"+name))));
        }
    }
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);
    public static final DeferredHolder<EntityType<?>, EntityType<Sovereign>> SOVEREIGN = ENTITIES.register("ashen_sovereign",
            () -> EntityType.Builder.<Sovereign>of(Sovereign::new, MobCategory.MONSTER)
                    .sized(1.85F, 3.9F).eyeHeight(3.25F).fireImmune().clientTrackingRange(12)
                    .updateInterval(1).build(ID + ":ashen_sovereign"));
    public static final DeferredHolder<EntityType<?>,EntityType<EmpressAttendant>> ATTENDANT=ENTITIES.register("empress_attendant",()->EntityType.Builder.<EmpressAttendant>of(EmpressAttendant::new,MobCategory.MISC).sized(.6F,1.95F).fireImmune().clientTrackingRange(10).build(ID+":empress_attendant"));
    public static final DeferredHolder<EntityType<?>,EntityType<ImperialTroop>> IMPERIAL_GUARD=ENTITIES.register("imperial_guard",()->EntityType.Builder.<ImperialTroop>of(ImperialTroop::new,MobCategory.MONSTER).sized(.65F,2.1F).fireImmune().clientTrackingRange(10).build(ID+":imperial_guard"));
    public static final DeferredHolder<EntityType<?>,EntityType<ImperialTroop>> IMPERIAL_PYROMANCER=ENTITIES.register("imperial_pyromancer",()->EntityType.Builder.<ImperialTroop>of(ImperialTroop::new,MobCategory.MONSTER).sized(.6F,1.95F).fireImmune().clientTrackingRange(10).build(ID+":imperial_pyromancer"));
    public static final DeferredHolder<EntityType<?>,EntityType<ImperialTroop>> IMPERIAL_CLERIC=ENTITIES.register("imperial_cleric",()->EntityType.Builder.<ImperialTroop>of(ImperialTroop::new,MobCategory.MONSTER).sized(.6F,1.95F).fireImmune().clientTrackingRange(10).build(ID+":imperial_cleric"));
    public static final DeferredHolder<EntityType<?>,EntityType<ImperialTroop>> IMPERIAL_SENTINEL=ENTITIES.register("imperial_sentinel",()->EntityType.Builder.<ImperialTroop>of(ImperialTroop::new,MobCategory.MONSTER).sized(.75F,2.2F).fireImmune().clientTrackingRange(10).build(ID+":imperial_sentinel"));
    public static final DeferredHolder<EntityType<?>,EntityType<ImperialTroop>> IMPERIAL_EMBER_KNIGHT=ENTITIES.register("imperial_ember_knight",()->EntityType.Builder.<ImperialTroop>of(ImperialTroop::new,MobCategory.MONSTER).sized(.7F,2.15F).fireImmune().clientTrackingRange(10).build(ID+":imperial_ember_knight"));
    public static final DeferredHolder<Item, Item> SEAL = ITEMS.register("ashen_seal", () -> new AshenSeal(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> HEART = ITEMS.register("sovereign_heart", () -> new SovereignHeart(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item, Item> SPEAR = ITEMS.register("sovereign_spear", () -> new SovereignSpear(new Item.Properties().rarity(Rarity.EPIC).fireResistant().attributes(SovereignSpear.attributes())));
    public static final DeferredHolder<Item, Item> EGG = ITEMS.register("ashen_sovereign_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(SOVEREIGN, 0x29232D, 0xFF992D, new Item.Properties()));
    private static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,ID);
    public static final DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<MoltenForgeMenu>> FORGE_MENU=MENUS.register("molten_forge",()->new net.minecraft.world.inventory.MenuType<>(MoltenForgeMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<Item,Item> SCRAP=ITEMS.register("molten_scrap",()->new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    public static final DeferredHolder<Item,Item> INGOT=ITEMS.register("soulforged_ingot",()->new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<net.minecraft.world.level.block.Block,net.minecraft.world.level.block.Block> SOULFORGE=BLOCKS.register("soulforge",()->new net.minecraft.world.level.block.Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.SMITHING_TABLE).strength(6F,1200F).requiresCorrectToolForDrops().lightLevel(state->9)));
    public static final DeferredHolder<Item,Item> SOULFORGE_ITEM=ITEMS.register("soulforge",()->new BlockItem(SOULFORGE.get(),new Item.Properties().fireResistant().rarity(Rarity.RARE)));
    public static final DeferredHolder<Item,Item> UPGRADE=ITEMS.register("soulforged_upgrade_smithing_template",()->new SmithingTemplateItem(
        net.minecraft.network.chat.Component.translatable("template.ashenruins.applies_to"),
        net.minecraft.network.chat.Component.translatable("template.ashenruins.ingredients"),
        net.minecraft.network.chat.Component.translatable("template.ashenruins.title"),
        net.minecraft.network.chat.Component.translatable("template.ashenruins.base"),
        net.minecraft.network.chat.Component.translatable("template.ashenruins.addition"),
        java.util.List.of(net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_sword"),net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_pickaxe"),net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_helmet"),net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_chestplate"),net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_leggings"),net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_boots")),
        java.util.List.of(net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_slot_ingot"))));
    private static final Tier TIER=new net.neoforged.neoforge.common.SimpleTier(net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL,3200,12F,6F,20,()->net.minecraft.world.item.crafting.Ingredient.of(INGOT.get()));
    private static final DeferredRegister<ArmorMaterial> ARMOR=DeferredRegister.create(Registries.ARMOR_MATERIAL,ID);
    private static final DeferredHolder<ArmorMaterial,ArmorMaterial> MATERIAL=ARMOR.register("soulforged",()->new ArmorMaterial(java.util.Map.of(ArmorItem.Type.HELMET,4,ArmorItem.Type.CHESTPLATE,9,ArmorItem.Type.LEGGINGS,7,ArmorItem.Type.BOOTS,4,ArmorItem.Type.BODY,12),20,net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_NETHERITE,()->net.minecraft.world.item.crafting.Ingredient.of(INGOT.get()),java.util.List.of(new ArmorMaterial.Layer(net.minecraft.resources.ResourceLocation.withDefaultNamespace("diamond"))),4F,.15F));
    public static final DeferredHolder<Item,Item> BLADE=ITEMS.register("sovereign_blade",()->new SovereignBlade(TIER,new Item.Properties().rarity(Rarity.EPIC).fireResistant().attributes(SwordItem.createAttributes(TIER,4,-2.4F))));
    public static final DeferredHolder<Item,Item> TOTEM=ITEMS.register("ascendant_totem",()->new AscendantTotem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item,Item> HELMET=ITEMS.register("soulforged_helmet",()->new MoltenArmorItem(MATERIAL,ArmorItem.Type.HELMET,new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(55)).fireResistant().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item,Item> CHESTPLATE=ITEMS.register("soulforged_chestplate",()->new MoltenArmorItem(MATERIAL,ArmorItem.Type.CHESTPLATE,new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(55)).fireResistant().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item,Item> LEGGINGS=ITEMS.register("soulforged_leggings",()->new MoltenArmorItem(MATERIAL,ArmorItem.Type.LEGGINGS,new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(55)).fireResistant().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item,Item> BOOTS=ITEMS.register("soulforged_boots",()->new MoltenArmorItem(MATERIAL,ArmorItem.Type.BOOTS,new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(55)).fireResistant().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item,Item> SWORD=ITEMS.register("soulforged_sword",()->new SwordItem(TIER,new Item.Properties().fireResistant().rarity(Rarity.EPIC).attributes(SwordItem.createAttributes(TIER,3,-2.4F))));
    public static final DeferredHolder<Item,Item> PICKAXE=ITEMS.register("soulforged_pickaxe",()->new PickaxeItem(TIER,new Item.Properties().fireResistant().rarity(Rarity.EPIC).attributes(PickaxeItem.createAttributes(TIER,1,-2.8F))));
    public static final DeferredHolder<Item,Item> AXE=ITEMS.register("soulforged_axe",()->new AxeItem(TIER,new Item.Properties().fireResistant().rarity(Rarity.EPIC).attributes(AxeItem.createAttributes(TIER,5F,-3F))));
    public static final DeferredHolder<Item,Item> SHOVEL=ITEMS.register("soulforged_shovel",()->new ShovelItem(TIER,new Item.Properties().fireResistant().rarity(Rarity.EPIC).attributes(ShovelItem.createAttributes(TIER,1.5F,-3F))));
    public static final DeferredHolder<Item,Item> HOE=ITEMS.register("soulforged_hoe",()->new HoeItem(TIER,new Item.Properties().fireResistant().rarity(Rarity.EPIC).attributes(HoeItem.createAttributes(TIER,-4,0F))));
    private static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,ID);
    public static final DeferredHolder<CreativeModeTab,CreativeModeTab> TAB=TABS.register("main",()->CreativeModeTab.builder()
        .title(net.minecraft.network.chat.Component.translatable("itemGroup.ashenruins"))
        .icon(()->new ItemStack(SEAL.get()))
        .displayItems((params,output)->{for(var item:java.util.List.of(SEAL,SOULFORGE_ITEM,UPGRADE,SCRAP,INGOT,BLADE,TOTEM,HELMET,CHESTPLATE,LEGGINGS,BOOTS,SWORD,PICKAXE,AXE,SHOVEL,HOE,EGG)) output.accept(item.get());}).build());
    public AshenRuins(IEventBus bus) {
        BLOCKS.register(bus); ENTITIES.register(bus); ARMOR.register(bus); ITEMS.register(bus); TABS.register(bus); MENUS.register(bus); SOUNDS.register(bus);
        bus.addListener(SovereignFx::register); bus.addListener(this::attributes); bus.addListener(this::creative);
    }
    private void attributes(EntityAttributeCreationEvent event) { event.put(SOVEREIGN.get(), Sovereign.attributes().build()); event.put(ATTENDANT.get(),EmpressAttendant.attributes().build());event.put(IMPERIAL_GUARD.get(),ImperialTroop.attributes(48,9,.25,9).build());event.put(IMPERIAL_PYROMANCER.get(),ImperialTroop.attributes(32,5,.23,5).build());event.put(IMPERIAL_CLERIC.get(),ImperialTroop.attributes(36,4,.23,6).build());event.put(IMPERIAL_SENTINEL.get(),ImperialTroop.attributes(56,11,.22,7).build());event.put(IMPERIAL_EMBER_KNIGHT.get(),ImperialTroop.attributes(50,9,.25,8).build()); }
    private void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) { event.accept(SEAL.get()); event.accept(INGOT.get()); event.accept(SCRAP.get()); event.accept(UPGRADE.get()); }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) for(var item:java.util.List.of(BLADE,TOTEM,HELMET,CHESTPLATE,LEGGINGS,BOOTS,SWORD)) event.accept(item.get());
        if(event.getTabKey()==CreativeModeTabs.TOOLS_AND_UTILITIES) for(var item:java.util.List.of(PICKAXE,AXE,SHOVEL,HOE)) event.accept(item.get());
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) event.accept(EGG.get());
    }
}
