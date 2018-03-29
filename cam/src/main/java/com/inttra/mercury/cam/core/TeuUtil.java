package com.inttra.mercury.cam.core;

import com.inttra.mercury.cam.core.model.ContainerType;

public class TeuUtil {
    private static final int TEU_LENGTH_IN_FEET = 20;

    public static float calculateTeu(ContainerType containerType, int amountOfContainers) {
        final int numberOfFeet = containerType.getLength() * amountOfContainers;
        final float numberOfTeu = (float) numberOfFeet / TEU_LENGTH_IN_FEET;
        // round up to nearest tenth
        return Math.round(numberOfTeu * 10) / 10.0f;
    }

    public static int calculateRoundedUpTeu(ContainerType containerType, int amountOfContainers) {
        final float teu = calculateTeu(containerType, amountOfContainers);
        return (int) Math.ceil(teu);
    }
}
