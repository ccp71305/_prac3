package com.inttra.mercury.booking.util;
import javax.inject.Singleton;
import java.math.BigInteger;
import java.time.Instant;
import java.util.HashMap;

/**
 * @author Prabhdeep Gill
 */
@Singleton
public class IdGenerator {
    private final int COUNTER_UPPERBOUND = 1024;
    private int counter;

    public synchronized String getUniqueId() {
    long bits = nextCounterValue() +
            Instant.now().toEpochMilli() << 8;// Ignoring first 8 bits
            getEcsTaskDefinitionId();
        return String.format("%017d",calculateCheckDigit(bits));
    }

    private int nextCounterValue()
    {
        if(counter < COUNTER_UPPERBOUND) {
            counter++;
        }
        else {
            counter = 0;
        }
        return counter;
    }
    // get ECS instance specific Id from data Store {max value 255}
    private int getEcsTaskDefinitionId() {
        // To do
        return 0;
    }

    // write code for check digit using DAMM method
    private Long calculateCheckDigit(Long longID) {
        // To do
        return longID;
    }
}