package rul.driedbricksmod;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {

    public static Item registerItem(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        return Registry.register(Registries.ITEM, Identifier.of(DriedBricksMod.MOD_ID, name), factory.apply(settings));
    }

    private static BlockItem registerBlockItem(String name, Block block) {
        Identifier id = Identifier.of(DriedBricksMod.MOD_ID, name);
        BlockItem item = new BlockItem(block, new Item.Settings());
        return Registry.register(Registries.ITEM, id, item);
    }

    public static final BlockItem WET_BRICK = registerBlockItem("wet_brick", ModBlocks.WET_BRICK);

    public static void registerModItems() {
        
    }
}
