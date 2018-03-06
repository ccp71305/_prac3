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
    private long counter;
    private long lastTimestamp;

    public synchronized String getUniqueId() {
        long currentTimestamp = Instant.now().toEpochMilli();
        if(counter < COUNTER_UPPERBOUND) {
            counter++;
        }
        else {
            counter = 0L;
        }
        while (counter == 0 && lastTimestamp == currentTimestamp) {
            currentTimestamp = Instant.now().toEpochMilli();
            System.out.println(currentTimestamp+"Still loop");
        }
        lastTimestamp = currentTimestamp;
        long bits = getEcsTaskDefinitionId()<< 54
            |(currentTimestamp - EPOCH_SEED) << 14
            |counter << 4
            ;
       /* System.out.println(Long.toBinaryString(bits));
        System.out.println(bits);*/
        //Long aLong = new BigInteger(bits, 2).longValue();
        return calculateCheckDigit(bits).toString();
    }

    // get ECS instance specific Id from data Store {max value 255}
    private long getEcsTaskDefinitionId() {
        // To do
        return 255L;
    }

    // write code for check digit using DAMM method
    private Long calculateCheckDigit(Long longID) {
        // To do
        return longID;
    }
}