package rul.driedbricksmod;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

public class WetBrickBlock extends BlockWithEntity {

    public static final IntProperty DRYING_LEVEL = IntProperty.of("drying_level", 0, 4);
    public static final EnumProperty<Direction.Axis> AXIS = Properties.HORIZONTAL_AXIS;
    public static final MapCodec<WetBrickBlock> CODEC = Block.createCodec(WetBrickBlock::new);
    
    // Forma del ladrillo: 12x4x6 en dirección Z (norte-sur)
    private static final VoxelShape BRICK_SHAPE_Z = VoxelShapes.cuboid(
        2.0/16.0, 0.0, 5.0/16.0,  // x_min, y_min, z_min
        14.0/16.0, 4.0/16.0, 11.0/16.0   // x_max, y_max, z_max
    );
    
    // Forma del ladrillo: 12x4x6 en dirección X (este-oeste)
    private static final VoxelShape BRICK_SHAPE_X = VoxelShapes.cuboid(
        5.0/16.0, 0.0, 2.0/16.0,  // x_min, y_min, z_min
        11.0/16.0, 4.0/16.0, 14.0/16.0   // x_max, y_max, z_max
    );

    @Override
    protected MapCodec<? extends WetBrickBlock> getCodec() {
        return CODEC;
    }

    public WetBrickBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
            .with(DRYING_LEVEL, 0)
            .with(AXIS, Direction.Axis.X));
    }
    
    public static Settings createSettings() {
        return Settings.copy(Blocks.TURTLE_EGG)
            .breakInstantly()
            .nonOpaque()
            .sounds(net.minecraft.sound.BlockSoundGroup.STONE);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(DRYING_LEVEL, AXIS);
    }
    
    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState()
            .with(DRYING_LEVEL, 0)
            .with(AXIS, ctx.getHorizontalPlayerFacing().getAxis());
    }
    
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(AXIS) == Direction.Axis.Z ? BRICK_SHAPE_Z : BRICK_SHAPE_X;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(AXIS) == Direction.Axis.Z ? BRICK_SHAPE_Z : BRICK_SHAPE_X;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new WetBrickBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return WetBrickBlock.validateTicker(type, ModBlockEntities.WET_BRICK_ENTITY, WetBrickBlockEntity::tick);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public void onStacksDropped(BlockState state, ServerWorld world, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.onStacksDropped(state, world, pos, tool, dropExperience);
        // Si está completamente seco (nivel 4), dropea ladrillo de Minecraft
        if (state.get(DRYING_LEVEL) == 4) {
            dropStack(world, pos, new ItemStack(net.minecraft.item.Items.BRICK));
        } else {
            // Si no está seco, dropea el bloque mojado
            dropStack(world, pos, new ItemStack(ModItems.WET_BRICK));
        }
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        long timeOfDay = world.getTimeOfDay() % 24000;

        // Mostrar partículas de secado durante el día sin lluvia
        if (timeOfDay >= 0 && timeOfDay < 12000 && !world.hasRain(pos)) {
            double d = pos.getX() + 0.25F + world.random.nextFloat() * 0.5F;
            double e = pos.getY() + 0.5F + world.random.nextFloat() * 0.25F;
            double f = pos.getZ() + 0.25F + world.random.nextFloat() * 0.5F;

            if (world.random.nextInt(20) == 0) {
                world.addParticle(ParticleTypes.CLOUD, d, e, f, 0.0, 0.0, 0.0);
            }
        }
    }

    public int getDryLevel(WorldAccess blockAccess, BlockPos pos) {
        return getDryLevel(blockAccess.getBlockState(pos));
    }

    public int getDryLevel(BlockState state) {
        return state.get(DRYING_LEVEL);
    }

    public static void setDryingLevel(World world, BlockPos pos, int dryLevel) {
        BlockState currentState = world.getBlockState(pos);
        BlockState newState = currentState.with(DRYING_LEVEL, dryLevel);
        world.setBlockState(pos, newState, 3);
    }

    public void onFinishedDrying(World world, BlockPos pos, BlockState state) {
        // Cuando llega al nivel máximo (4), el bloque está completamente seco
        // Se maneja en el drop del bloque
    }
}
