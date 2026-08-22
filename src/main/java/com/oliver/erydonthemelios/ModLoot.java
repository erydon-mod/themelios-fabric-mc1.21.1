package com.oliver.erydonthemelios;

import com.oliver.erydonthemelios.block.CorniceBlock;

import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.BlockStatePropertyLootCondition;
import net.minecraft.loot.condition.SurvivesExplosionLootCondition;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.predicate.StatePredicate;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class ModLoot {
    private ModLoot() {
    }

    public static void register() {
        LootTableEvents.REPLACE.register((key, original, source) -> {
            Identifier id = key.getValue();
            if (!ErydonThemelios.MOD_ID.equals(id.getNamespace())) {
                return null;
            }
            if (!id.getPath().startsWith("blocks/")) {
                return null;
            }
            if (original != LootTable.EMPTY) {
                return null;
            }

            String blockPath = id.getPath().substring("blocks/".length());
            Block block = Registries.BLOCK.get(Identifier.of(ErydonThemelios.MOD_ID, blockPath));
            if (block == Blocks.AIR) {
                return null;
            }

            ItemEntry.Builder<?> entry = ItemEntry.builder(block);
            if (block instanceof SlabBlock) {
                entry.apply(SetCountLootFunction.builder(ConstantLootNumberProvider.create(2.0F))
                        .conditionally(BlockStatePropertyLootCondition.builder(block)
                                .properties(StatePredicate.Builder.create()
                                        .exactMatch(SlabBlock.TYPE, SlabType.DOUBLE))));
            }
            if (block instanceof CorniceBlock) {
                for (CorniceBlock.CorniceShape shape : CorniceBlock.CorniceShape.values()) {
                    if (!shape.isStraight()) {
                        entry.apply(SetCountLootFunction.builder(ConstantLootNumberProvider.create(2.0F))
                                .conditionally(BlockStatePropertyLootCondition.builder(block)
                                        .properties(StatePredicate.Builder.create()
                                                .exactMatch(CorniceBlock.SHAPE, shape))));
                    }
                }
            }

            LootPool.Builder pool = LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1.0F))
                    .with(entry)
                    .conditionally(SurvivesExplosionLootCondition.builder());

            return LootTable.builder()
                    .type(LootContextTypes.BLOCK)
                    .pool(pool)
                    .build();
        });
    }
}
