package com.david.nuclear;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class NuclearMod implements ModInitializer {
    public static final String MOD_ID = "nuclear";

    public static final RegistryKey<Block> FAT_MAN_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(MOD_ID, "fat_man"));
    public static final RegistryKey<Item> FAT_MAN_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "fat_man"));
    public static final RegistryKey<Item> FUEL_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "plutonium_fuel"));

    public static final Block FAT_MAN_BLOCK = Registry.register(
            Registries.BLOCK,
            FAT_MAN_BLOCK_KEY,
            new FatManBlock(AbstractBlock.Settings.copy(Blocks.IRON_BLOCK).registryKey(FAT_MAN_BLOCK_KEY).strength(-1.0f, 3600000.0f))
    );

    public static final Item FAT_MAN_ITEM = Registry.register(
            Registries.ITEM,
            FAT_MAN_ITEM_KEY,
            new BlockItem(FAT_MAN_BLOCK, new Item.Settings().registryKey(FAT_MAN_ITEM_KEY).maxCount(1))
    );

    public static final Item PLUTONIUM_FUEL = Registry.register(
            Registries.ITEM,
            FUEL_ITEM_KEY,
            new Item(new Item.Settings().registryKey(FUEL_ITEM_KEY).maxCount(16))
    );

    public static final BlockEntityType<FatManBlockEntity> FAT_MAN_BE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(MOD_ID, "fat_man_be"),
            FabricBlockEntityTypeBuilder.create(FatManBlockEntity::new, FAT_MAN_BLOCK).build()
    );

    public static final ScreenHandlerType<FatManScreenHandler> FAT_MAN_SCREEN_HANDLER = Registry.register(
            Registries.SCREEN_HANDLER,
            Identifier.of(MOD_ID, "fat_man_gui"),
            new ScreenHandlerType<>(FatManScreenHandler::new, FeatureFlags.VANILLA_FEATURES)
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            entries.add(FAT_MAN_ITEM);
            entries.add(PLUTONIUM_FUEL);
        });

        ServerTickEvents.END_WORLD_TICK.register(OptimizedExplosionManager::tick);
    }
}
