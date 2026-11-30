package fi.rotclient.rebuild.illegal;

final class ViewmodelSettings {
    boolean enabled, noHaste, noEquip, noBowSwing, noSwingReset, applyToHand;
    int swingSpeed;
    double offsetX, offsetY, offsetZ;
    double scaleX = 1, scaleY = 1, scaleZ = 1;
    double rotX, rotY, rotZ;
    double swingX = 1, swingY = 1, swingZ = 1;

    void normalize() {
        swingSpeed = ViewmodelPolicy.clampSpeed(swingSpeed);
        offsetX = ViewmodelPolicy.clampOffset(offsetX);
        offsetY = ViewmodelPolicy.clampOffset(offsetY);
        offsetZ = ViewmodelPolicy.clampOffset(offsetZ);
        scaleX = ViewmodelPolicy.clampScale(scaleX);
        scaleY = ViewmodelPolicy.clampScale(scaleY);
        scaleZ = ViewmodelPolicy.clampScale(scaleZ);
        rotX = ViewmodelPolicy.clampRotation(rotX);
        rotY = ViewmodelPolicy.clampRotation(rotY);
        rotZ = ViewmodelPolicy.clampRotation(rotZ);
        swingX = ViewmodelPolicy.clampSwing(swingX);
        swingY = ViewmodelPolicy.clampSwing(swingY);
        swingZ = ViewmodelPolicy.clampSwing(swingZ);
    }
}
