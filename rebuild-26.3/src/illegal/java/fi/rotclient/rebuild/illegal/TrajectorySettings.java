package fi.rotclient.rebuild.illegal;

final class TrajectorySettings {
    boolean enabled;
    boolean bows = true;
    boolean pearls = true;
    boolean lines = true;
    boolean boxes = true;
    boolean entities = true;
    int range = 60;
    int width = 2;
    int color = 0x74C7EC;
    boolean depth = true;

    void normalize() {
        range = Math.clamp(range, 20, 120);
        width = Math.clamp(width, 1, 5);
        color &= 0xFFFFFF;
    }
}
