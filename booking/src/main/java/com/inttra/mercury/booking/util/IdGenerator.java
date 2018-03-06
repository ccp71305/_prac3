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
    private final long EPOCH_SEED = 1514768400000L;// Epoch(seconds)value of Jan 1 2018
    private int counter;

    public synchronized String getUniqueId() {
    String bits = Integer.toBinaryString(nextCounterValue()) +
            Long.toBinaryString(Instant.now().toEpochMilli() - EPOCH_SEED) +
            Integer.toBinaryString(getEcsTaskDefinitionId());
        //System.out.println(bits);
        Long aLong = new BigInteger(bits, 2).longValue();
        return String.format("%017d",calculateCheckDigit(aLong));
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