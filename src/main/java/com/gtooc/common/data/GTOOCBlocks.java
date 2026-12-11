package com.gtooc.common.data;

import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gto.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class GTOOCBlocks {
    public static final String TESLA_BASE_ID = "tesla_base_casing";
    public static final String TESLA_TOROID_ID = "tesla_toroid_casing";
    public static final String TESLA_SECONDARY_ID = "tesla_secondary_windings";
    public static final String TESLA_PRIMARY_ID = "tesla_primary_windings_iv";

    private static BlockEntry<Block> teslaBase;
    private static BlockEntry<Block> teslaToroid;
    private static BlockEntry<Block> teslaSecondary;
    private static BlockEntry<Block> teslaPrimary;

    private GTOOCBlocks() {}

    static void register(GTRegistrate registrate) {
        teslaBase = registerCasing(registrate, TESLA_BASE_ID);
        teslaToroid = registerCasing(registrate, TESLA_TOROID_ID);
        teslaSecondary = registerCasing(registrate, TESLA_SECONDARY_ID);
        teslaPrimary = registerCasing(registrate, TESLA_PRIMARY_ID);
    }

    private static BlockEntry<Block> registerCasing(GTRegistrate registrate, String id) {
        return registrate.block(id, Block::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .simpleItem()
                .register();
    }

    public static Block teslaBase() {
        return teslaBase.get();
    }

    public static Block teslaToroid() {
        return teslaToroid.get();
    }

    public static Block teslaSecondary() {
        return teslaSecondary.get();
    }

    public static Block teslaPrimary() {
        return teslaPrimary.get();
    }
}
