package rul.driedbricksmod;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WetBrickBlockEntity extends BlockEntity {
    protected int dryingTime = 0;
    // Tiempo total para secar completamente en ticks (33 minutos)
    private static final int TIME_TO_DRY = (5 / 3 * 20 * 60 * 20);
    
    private static final int RAIN_DECAY = 10;

    private boolean isDrying = false;

    public WetBrickBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WET_BRICK_ENTITY, pos, state);
    }

    public int getDryingTime() {
        return dryingTime;
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        this.dryingTime = nbt.getInt("DryingTime");
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        nbt.putInt("DryingTime", this.dryingTime);
    }

    @Override
    public BlockEntityUpdateS2CPacket toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    public static void tick(World world, BlockPos pos, BlockState state, WetBrickBlockEntity be) {
        if (!world.isClient) {
            be.updateDrying();
        }
    }

    public void updateDrying() {
        boolean newDrying;

        assert world != null;
        int lightLevel = world.getLightLevel(pos);
        // Se seca si tiene suficiente luz (nivel 15+ = día)
        newDrying = lightLevel >= 15;

        if (newDrying != isDrying) {
            isDrying = newDrying;
            world.markDirty(pos);
        }

        WetBrickBlock brickBlock = (WetBrickBlock) world.getBlockState(pos).getBlock();

        if (isDrying) {
            dryingTime++;

            if (dryingTime >= TIME_TO_DRY) {
                // Completamente seco - establecer al nivel máximo
                WetBrickBlock.setDryingLevel(world, pos, 4);
                return;
            }
        } else {
            // Si está lloviendo, retrocede el secado
            if (isRainingOnBrick(world, pos)) {
                dryingTime -= RAIN_DECAY;

                if (dryingTime < 0) {
                    dryingTime = 0;
                }
            }
        }

        // Actualizar el nivel visual de secado
        int displayedDryLevel = brickBlock.getDryLevel(world, pos);
        int currentDryLevel = computeDryLevel();

        if (displayedDryLevel != currentDryLevel) {
            WetBrickBlock.setDryingLevel(world, pos, currentDryLevel);
        }
    }

    public boolean isRainingOnBrick(World world, BlockPos pos) {
        return world.isRaining() && world.hasRain(pos);
    }

    private int computeDryLevel() {
        if (dryingTime > 0) {
            // Calcular el nivel de 0 a 4 basado en el tiempo de secado
            int dryLevel = (int) (((float) dryingTime / (float) TIME_TO_DRY) * 4F);
            return MathHelper.clamp(dryLevel, 0, 4);
        }
        return 0;
    }
}
