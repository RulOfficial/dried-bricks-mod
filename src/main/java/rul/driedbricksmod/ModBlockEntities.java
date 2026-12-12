package rul.driedbricksmod;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlockEntities {
    
    public static BlockEntityType<WetBrickBlockEntity> WET_BRICK_ENTITY;

    public static void registerModBlockEntities() {
        // Se registra después de que ModBlocks esté inicializado
        WET_BRICK_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(DriedBricksMod.MOD_ID, "wet_brick_block_entity"),
            FabricBlockEntityTypeBuilder.create(WetBrickBlockEntity::new, ModBlocks.WET_BRICK).build()
        );
    }
}