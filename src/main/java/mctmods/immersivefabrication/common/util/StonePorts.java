package mctmods.immersivefabrication.common.util;

import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import com.immersiveconvergence.api.multiblock.blocks.util.MultiblockFace;
import java.util.List;

public final class StonePorts {
    private StonePorts() {}

    public static MultiblockFace port(List<PoIJSONSchema> pois, String name) { return new MultiblockFace(MultiblockPOIHelper.getFacing(pois, name), MultiblockPOIHelper.getPosList(pois, name).get(0)); }

    public static boolean at(MultiblockFace poi, CapabilityPosition position) { return poi.face() == position.side() && poi.posInMultiblock().equals(position.posInMultiblock()); }
}
