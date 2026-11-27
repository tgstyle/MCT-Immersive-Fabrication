package mctmods.immersivefabrication.common.multiblocks.stone.tarstill;

import net.minecraft.nbt.NBTTagCompound;

public class TarStillCooking {
    public static final class Result {
        public boolean consume;
        public int gas;
        public int creosote;
    }

    private int progress;
    private int creosoteRemainder;
    private int burn;
    private int burnMax;
    private boolean paused;

    public Result tick(int fuelBurnTime, int gas, int creosoteAmount) {
        Result result = new Result();
        if (burn == 0 && fuelBurnTime <= 0) {
            paused = false;
            return result;
        }
        int next = progress + 1;
        int needGas = next * TarStillRules.GAS_PER_CYCLE / TarStillRules.CYCLE_TICKS - progress * TarStillRules.GAS_PER_CYCLE / TarStillRules.CYCLE_TICKS;
        int half = creosoteRemainder + next * TarStillRules.CREOSOTE_HALF_PER_CYCLE / TarStillRules.CYCLE_TICKS - progress * TarStillRules.CREOSOTE_HALF_PER_CYCLE / TarStillRules.CYCLE_TICKS;
        int needCreosote = half / 2;
        if (gas <= 0 || gas < needGas || creosoteAmount + needCreosote > TarStillRules.TANK) {
            paused = true;
            return result;
        }
        paused = false;
        if (burn == 0) {
            result.consume = true;
            burn = fuelBurnTime;
            burnMax = fuelBurnTime;
        }
        burn--;
        progress = next % TarStillRules.CYCLE_TICKS;
        creosoteRemainder = half % 2;
        result.gas = needGas;
        result.creosote = needCreosote;
        return result;
    }

    public boolean lit() { return burn > 0; }

    public boolean paused() { return paused; }

    public int progress() { return progress; }

    public int burn() { return burn; }

    public int burnMax() { return burnMax; }

    public void writeNBT(NBTTagCompound tag) {
        tag.setInteger("processTimeRemaining", progress == 0 ? 0 : TarStillRules.CYCLE_TICKS - progress);
        tag.setInteger("creosoteRemainder", creosoteRemainder);
        tag.setInteger("burnRemaining", burn);
        tag.setInteger("totalBurnTime", burnMax);
        tag.setBoolean("paused", paused);
    }

    public void readNBT(NBTTagCompound tag) {
        int remaining = tag.getInteger("processTimeRemaining");
        progress = remaining <= 0 ? 0 : TarStillRules.CYCLE_TICKS - Math.min(remaining, TarStillRules.CYCLE_TICKS);
        creosoteRemainder = tag.getInteger("creosoteRemainder");
        burn = tag.getInteger("burnRemaining");
        burnMax = tag.getInteger("totalBurnTime");
        paused = tag.getBoolean("paused");
    }
}
