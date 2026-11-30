package fi.rotclient.rebuild.illegal;

final class AutoFishingSettings {
    enum Ability { HYPERION, FIRE_VEIL, SOUL_WHIP, FLAMING_FLAY }

    boolean enabled;
    boolean pull = true;
    int pullDelay = 1;
    int pullVariance;
    boolean recast;
    boolean recastCheck;
    int recastDelay = 1;
    int recastVariance;
    boolean useAbility;
    Ability ability = Ability.HYPERION;
    int abilityClicks = 2;
    int lookVariation = 2;
    int abilityRecastDelay = 4;
    boolean frozenBlaze;
    int moveEverySeconds = 20;

    void normalize() {
        pullDelay = Math.clamp(pullDelay, 0, 5);
        pullVariance = Math.clamp(pullVariance, 0, 3);
        recastDelay = Math.clamp(recastDelay, 0, 10);
        recastVariance = Math.clamp(recastVariance, 0, 5);
        if (ability == null) ability = Ability.HYPERION;
        abilityClicks = Math.clamp(abilityClicks, 1, 5);
        lookVariation = Math.clamp(lookVariation, 0, 10);
        abilityRecastDelay = Math.clamp(abilityRecastDelay, 0, 20);
        moveEverySeconds = Math.clamp(moveEverySeconds, 5, 40);
    }
}
