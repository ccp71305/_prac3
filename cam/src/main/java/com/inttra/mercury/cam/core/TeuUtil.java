package com.inttra.mercury.cam.core;

import com.inttra.mercury.cam.core.model.ContainerType;

public class TeuUtil {

    public static float calculateTeu(ContainerType containerType, int amountOfContainers) {
        final double numberOfTeu = containerType.getTeu() * amountOfContainers;
        // round up to nearest tenth
        return Math.round(numberOfTeu * 10) / 10.0f;
    }

    public static int calculateRoundedUpTeu(ContainerType containerType, int amountOfContainers) {
        final float teu = calculateTeu(containerType, amountOfContainers);
        return (int) Math.ceil(teu);
    }
}
