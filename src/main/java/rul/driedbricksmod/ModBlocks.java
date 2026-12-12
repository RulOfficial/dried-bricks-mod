package rul.driedbricksmod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {
    
    private static WetBrickBlock registerWetBrickBlock(String name, AbstractBlock.Settings blockSettings) {
        Identifier id = Identifier.of(DriedBricksMod.MOD_ID, name);
        WetBrickBlock block = new WetBrickBlock(blockSettings);
        return Registry.register(Registries.BLOCK, id, block);
    }
    
    public static final WetBrickBlock WET_BRICK = registerWetBrickBlock("wet_brick", WetBrickBlock.createSettings());
    
    public static void registerModBlocks() {}
}
