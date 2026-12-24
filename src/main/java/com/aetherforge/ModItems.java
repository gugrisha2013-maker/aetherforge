package com.aetherforge;

import com.aetherforge.item.AetherStaffItem;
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

    // Tool / Weapon
    public static final DeferredItem<Item> AETHER_STAFF = ITEMS.register("aether_staff",
            () -> new AetherStaffItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    // Block items
    public static final DeferredItem<BlockItem> AETHER_COLLECTOR = ITEMS.registerSimpleBlockItem(ModBlocks.AETHER_COLLECTOR);
    public static final DeferredItem<BlockItem> AETHER_PYLON = ITEMS.registerSimpleBlockItem(ModBlocks.AETHER_PYLON);
    public static final DeferredItem<BlockItem> RUNIC_FURNACE = ITEMS.registerSimpleBlockItem(ModBlocks.RUNIC_FURNACE);
    public static final DeferredItem<BlockItem> SOUL_EXTRACTOR = ITEMS.registerSimpleBlockItem(ModBlocks.SOUL_EXTRACTOR);
    public static final DeferredItem<BlockItem> CHRONO_COIL = ITEMS.registerSimpleBlockItem(ModBlocks.CHRONO_COIL);
    public static final DeferredItem<BlockItem> RIFT_ANCHOR = ITEMS.registerSimpleBlockItem(ModBlocks.RIFT_ANCHOR);
    public static final DeferredItem<BlockItem> AETHER_OBELISK = ITEMS.registerSimpleBlockItem(ModBlocks.AETHER_OBELISK);

    private ModItems() {}
}
