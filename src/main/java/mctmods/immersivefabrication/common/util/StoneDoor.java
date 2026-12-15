package mctmods.immersivefabrication.common.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public final class StoneDoor {
    private static final int TICKS = 10;
    private static final float ANGLE = -90.0F;
    private boolean open;
    private long time;

    public boolean isOpen() { return open; }

    public void set(boolean open, long time) {
        this.open = open;
        this.time = time;
    }

    public void write(CompoundTag nbt) {
        nbt.putBoolean("doorOpen", open);
        nbt.putLong("doorTime", time);
    }

    public void read(CompoundTag nbt) {
        open = nbt.getBoolean("doorOpen");
        time = nbt.getLong("doorTime");
    }

    public float angle(Level level, float partialTicks) {
        float t = Mth.clamp(((level.getGameTime() - time) + partialTicks) / TICKS, 0.0F, 1.0F);
        float eased = t * t * (3.0F - 2.0F * t);
        return ANGLE * (open ? eased : 1.0F - eased);
    }
}
