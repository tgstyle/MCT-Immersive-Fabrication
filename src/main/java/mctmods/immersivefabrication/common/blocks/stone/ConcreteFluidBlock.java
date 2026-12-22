package mctmods.immersivefabrication.common.blocks.stone;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.stone.types.ConcreteType;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import com.immersiveconvergence.api.fluid.ICBlockFluid;
import com.immersiveconvergence.api.util.ICUtils;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fluids.Fluid;

import javax.annotation.Nonnull;
import java.util.Random;

public class ConcreteFluidBlock extends ICBlockFluid {
    private static final PropertyInteger TIMER = PropertyInteger.create("timer", 0, 15);
    private static final int QUANTA = 16;
    private static final int SET_TIME = 14;
    private static final int SLAB_LEVEL = 6;

    public ConcreteFluidBlock(Fluid fluid) {
        super(fluid, Material.WATER, ImmersiveFabrication.MODID, "fluid_" + fluid.getName());
        setQuantaPerBlock(QUANTA);
    }

    @Override @Nonnull protected BlockStateContainer createBlockState() { return new ExtendedBlockState(this, new IProperty<?>[] {LEVEL, TIMER}, FLUID_RENDER_PROPS.toArray(new IUnlistedProperty<?>[0])); }

    @Override public void updateTick(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull IBlockState state, @Nonnull Random rand) {
        if (!isSourceBlock(world, pos) && ForgeEventFactory.canCreateFluidSource(world, pos, state, false)) { createSource(world, pos, state); }
        int level = state.getValue(LEVEL);
        int timer = state.getValue(TIMER);
        int quantaRemaining = quantaPerBlock - level;
        if (timer >= Math.min(SET_TIME, quantaRemaining)) {
            world.setBlockState(pos, level >= SLAB_LEVEL ? ICUtils.stateOf(IFabBlocks.concreteSlab.slab, ConcreteType.CONCRETE) : ICUtils.stateOf(IFabBlocks.concrete, ConcreteType.CONCRETE));
            return;
        }
        state = state.withProperty(TIMER, Math.min(15, timer + 1));
        world.setBlockState(pos, state);
        if (quantaRemaining < quantaPerBlock) {
            int expected = expectedQuanta(world, pos);
            evenOut(world, pos, level);
            if (expected != quantaRemaining) {
                quantaRemaining = expected;
                if (expected <= 0) { world.setBlockToAir(pos); }
                else {
                    world.setBlockState(pos, state.withProperty(LEVEL, quantaPerBlock - expected), 2);
                    world.scheduleUpdate(pos, this, tickRate);
                    world.notifyNeighborsOfStateChange(pos, this, true);
                }
            }
        }
        else { world.setBlockState(pos, getDefaultState(), 2); }
        if (canDisplace(world, pos.up(densityDir))) {
            flow(world, pos.up(densityDir), 1, timer);
            return;
        }
        int flowLevel = quantaPerBlock - quantaRemaining + 1;
        if (flowLevel >= quantaPerBlock) {
            hold(world, pos, state, timer);
            return;
        }
        if (isSourceBlock(world, pos) || !isFlowingVertically(world, pos)) {
            if (world.getBlockState(pos.down(densityDir)).getBlock() == this) { flowLevel = 1; }
            boolean[] flowTo = getOptimalFlowDirections(world, pos);
            boolean hasFlown = false;
            for (int i = 0; i < SIDES.size(); i++) { if (flowTo[i]) { hasFlown |= flow(world, pos.offset(SIDES.get(i)), flowLevel, timer); } }
            if (!hasFlown) { hold(world, pos, state, timer); }
        }
    }

    private void createSource(World world, BlockPos pos, IBlockState state) {
        int sources = 0;
        for (EnumFacing side : EnumFacing.HORIZONTALS) { if (isSourceBlock(world, pos.offset(side))) { sources++; } }
        if (sources >= 2 && (world.getBlockState(pos.up(densityDir)).getMaterial().isSolid() || isSourceBlock(world, pos.up(densityDir)))) { world.setBlockState(pos, state.withProperty(LEVEL, 0)); }
    }

    private int expectedQuanta(World world, BlockPos pos) {
        BlockPos from = pos.down(densityDir);
        if (world.getBlockState(from).getBlock() == this) { return quantaPerBlock - 1; }
        for (EnumFacing side : EnumFacing.HORIZONTALS) { if (world.getBlockState(from.offset(side)).getBlock() == this) { return quantaPerBlock - 1; } }
        int largest = -100;
        for (EnumFacing side : EnumFacing.HORIZONTALS) { largest = getLargerQuanta(world, pos.offset(side), largest); }
        return largest - 1;
    }

    private void evenOut(World world, BlockPos pos, int level) {
        int total = level;
        int blocks = 1;
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            IBlockState other = world.getBlockState(pos.offset(side));
            if (other.getBlock() == this) {
                blocks++;
                total += other.getValue(LEVEL);
            }
        }
        int even = (int)Math.ceil(total / (float)blocks);
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            IBlockState other = world.getBlockState(pos.offset(side));
            if (other.getBlock() == this) { world.setBlockState(pos.offset(side), other.withProperty(LEVEL, even)); }
        }
    }

    private void hold(World world, BlockPos pos, IBlockState state, int timer) {
        world.setBlockState(pos, state.withProperty(TIMER, Math.min(15, timer + 1)));
        world.scheduleUpdate(pos, this, tickRate);
    }

    private boolean flow(World world, BlockPos pos, int level, int timer) {
        if (!displaceIfPossible(world, pos)) { return false; }
        world.setBlockState(pos, getDefaultState().withProperty(LEVEL, level).withProperty(TIMER, timer));
        return true;
    }
}
