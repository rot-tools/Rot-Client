package fi.rotclient.rebuild.illegal;

/** No Render options. All filters remain disabled until explicitly enabled. */
public final class RenderOptimizerSettings {
    public boolean enabled;
    public boolean fog, explosions, emptyTooltips, fireOverlay, breakParticles;
    public boolean recipeBook;
    public boolean deadEntities, deadPoof, lightning, fallingBlocks, entityFire;
    public boolean mageBeam, iceSpray, powderCoating, soulweaverSkulls, guidedSheep;
    public boolean bonePlating, healerFairy, treeBits, cocoonAnimation, nausea;
    public boolean expOrbs, stuckArrows;
    public VignetteMode vignetteMode = VignetteMode.NONE;

    public enum VignetteMode { NONE, AMBIENT, DANGER, BOTH }
}
