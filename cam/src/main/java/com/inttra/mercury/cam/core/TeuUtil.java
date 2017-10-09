package com.inttra.mercury.cam.core;

import com.inttra.mercury.cam.core.model.ContainerType;

import static java.lang.Math.round;

public class TeuUtil {

    public static final float TEU_LENGTH = 20.0f;

    public static float calculateTeu(ContainerType containerType, int quantity) {
        final int numberOfFeet = containerType.getLength() * quantity;
        final float numberOfTeu = numberOfFeet / TEU_LENGTH;
        // round up to nearest tenth
        return round(numberOfTeu * 10) / 10.0f;
    }
}
