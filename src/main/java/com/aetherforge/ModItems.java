package com.aetherforge;

import com.aetherforge.item.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AetherForge.MOD_ID);

    // Materials & Essences
    public static final DeferredItem<Item> AETHER_CRYSTAL = ITEMS.register("aether_crystal",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> AETHER_INGOT = ITEMS.register("aether_ingot",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> SOUL_SHARD = ITEMS.register("soul_shard",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> ESSENCE_FIRE = ITEMS.register("essence_fire",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> ESSENCE_STORM = ITEMS.register("essence_storm",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> ESSENCE_VITAL = ITEMS.register("essence_vital",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> ESSENCE_VOID = ITEMS.register("essence_void",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

    public static final DeferredItem<Item> CHRONO_CORE = ITEMS.register("chrono_core",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

    // Tools, Weapons & Relics
    public static final DeferredItem<Item> AETHER_STAFF = ITEMS.register("aether_staff",
            () -> new AetherStaffItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredItem<Item> AETHER_BLADE = ITEMS.register("aether_blade",
            () -> new AetherBladeItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredItem<Item> AETHER_DRILL = ITEMS.register("aether_drill",
            () -> new AetherDrillItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredItem<Item> CHRONO_CHARM = ITEMS.register("chrono_charm",
            () -> new ChronoCharmItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final DeferredItem<Item> AETHER_CODEX = ITEMS.register("aether_codex",
            () -> new AetherCodexItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    // Aether Armor Set
    public static final DeferredItem<Item> AETHER_HELMET = ITEMS.register("aether_helmet",
            () -> new ArmorItem(ModArmorMaterials.AETHER, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(32)).rarity(Rarity.RARE)));

    public static final DeferredItem<Item> AETHER_CHESTPLATE = ITEMS.register("aether_chestplate",
            () -> new ArmorItem(ModArmorMaterials.AETHER, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(32)).rarity(Rarity.RARE)));

    public static final DeferredItem<Item> AETHER_LEGGINGS = ITEMS.register("aether_leggings",
            () -> new ArmorItem(ModArmorMaterials.AETHER, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(32)).rarity(Rarity.RARE)));

    public static final DeferredItem<Item> AETHER_BOOTS = ITEMS.register("aether_boots",
            () -> new ArmorItem(ModArmorMaterials.AETHER, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(32)).rarity(Rarity.RARE)));

    // Essence Phials (drinkable buffs)
    public static final DeferredItem<Item> PHIAL_FIRE = ITEMS.register("phial_fire",
            () -> new EssencePhialItem(new FoodProperties.Builder().nutrition(0).saturationModifier(0f).alwaysEdible()
                    .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0), 1.0f)
                    .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 0), 1.0f).build(),
                    "tooltip.aetherforge.phial_fire", new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> PHIAL_STORM = ITEMS.register("phial_storm",
            () -> new EssencePhialItem(new FoodProperties.Builder().nutrition(0).saturationModifier(0f).alwaysEdible()
                    .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1), 1.0f)
                    .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 1), 1.0f).build(),
                    "tooltip.aetherforge.phial_storm", new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> PHIAL_VITAL = ITEMS.register("phial_vital",
            () -> new EssencePhialItem(new FoodProperties.Builder().nutrition(2).saturationModifier(0.5f).alwaysEdible()
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 600, 1), 1.0f)
                    .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 600, 1), 1.0f).build(),
                    "tooltip.aetherforge.phial_vital", new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> PHIAL_VOID = ITEMS.register("phial_void",
            () -> new EssencePhialItem(new FoodProperties.Builder().nutrition(0).saturationModifier(0f).alwaysEdible()
                    .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0), 1.0f)
                    .effect(() -> new MobEffectInstance(MobEffects.INVISIBILITY, 1200, 0), 1.0f)
                    .effect(() -> new MobEffectInstance(MobEffects.SLOW_FALLING, 1200, 0), 1.0f).build(),
                    "tooltip.aetherforge.phial_void", new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

    // Block items
    public static final DeferredItem<BlockItem> AETHER_COLLECTOR = ITEMS.registerSimpleBlockItem(ModBlocks.AETHER_COLLECTOR);
    public static final DeferredItem<BlockItem> AETHER_PYLON = ITEMS.registerSimpleBlockItem(ModBlocks.AETHER_PYLON);
    public static final DeferredItem<BlockItem> AETHER_BATTERY = ITEMS.registerSimpleBlockItem(ModBlocks.AETHER_BATTERY);
    public static final DeferredItem<BlockItem> AETHER_INFUSER = ITEMS.registerSimpleBlockItem(ModBlocks.AETHER_INFUSER);
    public static final DeferredItem<BlockItem> RUNIC_FURNACE = ITEMS.registerSimpleBlockItem(ModBlocks.RUNIC_FURNACE);
    public static final DeferredItem<BlockItem> SOUL_EXTRACTOR = ITEMS.registerSimpleBlockItem(ModBlocks.SOUL_EXTRACTOR);
    public static final DeferredItem<BlockItem> CHRONO_COIL = ITEMS.registerSimpleBlockItem(ModBlocks.CHRONO_COIL);
    public static final DeferredItem<BlockItem> RIFT_ANCHOR = ITEMS.registerSimpleBlockItem(ModBlocks.RIFT_ANCHOR);
    public static final DeferredItem<BlockItem> AETHER_OBELISK = ITEMS.registerSimpleBlockItem(ModBlocks.AETHER_OBELISK);
    public static final DeferredItem<BlockItem> AETHER_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.AETHER_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_AETHER_ORE = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_AETHER_ORE);

    private ModItems() {}
}
