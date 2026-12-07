package mctmods.immersivefabrication.common.blocks.metal.structure;

import com.immersiveconvergence.api.block.ICBlockBase.IBlockEnum;

@SuppressWarnings("unused")
public enum StructureType implements IBlockEnum {
    FLUID_PIPE,
    FLUID_PLACER,
    HEATING_ELEMENT,
    INDUSTRIAL_PUMP,
    INDUSTRIAL_PUMP_TOP {
        @Override public boolean listForCreative() { return false; }
    }
}
