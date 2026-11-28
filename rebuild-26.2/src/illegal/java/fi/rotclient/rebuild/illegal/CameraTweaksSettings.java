package fi.rotclient.rebuild.illegal;

final class CameraTweaksSettings {
    static final float MIN_DISTANCE = 3f;
    static final float MAX_DISTANCE = 15f;
    static final float DEFAULT_DISTANCE = 4f;

    boolean enabled;
    boolean noFront = true;
    boolean clip;
    boolean customDistance;
    float distance = DEFAULT_DISTANCE;

    void normalize() {
        distance = Float.isFinite(distance) ? Math.clamp(distance, MIN_DISTANCE, MAX_DISTANCE) : DEFAULT_DISTANCE;
    }
}
