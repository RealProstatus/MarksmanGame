package org.example.marksmangame.factory;

import org.example.marksmangame.model.Target;

public class TargetFactory {
    private static final String NEAR_ID = "near-target";
    private static final String FAR_ID = "far-target";
    private static final double NEAR_X_RATIO = 0.5;
    private static final double NEAR_RADIUS = 30.0;
    private static final double NEAR_SPEED = 2.0;
    private static final int NEAR_POINTS = 1;

    private static final double FAR_X_RATIO = 0.8;
    private static final double FAR_RADIUS = NEAR_RADIUS / 2.0;
    private static final double FAR_SPEED = NEAR_SPEED * 2.0;
    private static final int FAR_POINTS = 2;

    private TargetFactory() {
    }

    // Near target follows the lab rules: bigger, slower, worth less
    public static Target createNearTarget(double fieldWidth, double fieldHeight) {
        double startY = fieldHeight / 2;
        return new Target(NEAR_ID, NEAR_X_RATIO, fieldWidth, startY, NEAR_RADIUS, NEAR_SPEED, NEAR_POINTS);
    }

    // Far target is smaller, faster, and pays more
    public static Target createFarTarget(double fieldWidth, double fieldHeight) {
        double startY = fieldHeight / 2;
        return new Target(FAR_ID, FAR_X_RATIO, fieldWidth, startY, FAR_RADIUS, FAR_SPEED, FAR_POINTS);
    }
}
