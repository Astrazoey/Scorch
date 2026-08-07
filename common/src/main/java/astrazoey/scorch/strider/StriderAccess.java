package astrazoey.scorch.strider;

public interface StriderAccess {
    boolean scorch$hasHair();
    int scorch$getHairStyle();
    int scorch$getHairGrowthTicks();

    void scorch$setHasHair(boolean hasHair);
    void scorch$setHairStyle(int style);
    void scorch$setHairGrowthTicks(int ticks);
    void scorch$feedWarpedRoots();
    void scorch$shear();
    void scorch$cycleHairStyle();
    void scorch$tickHairGrowth();
}
