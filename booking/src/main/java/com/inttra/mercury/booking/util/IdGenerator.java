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
    private static final int COUNTER_UPPERBOUND = 1024;
    private static final long EPOCH_SEED = 1514768400000L;// Epoch(seconds)value of Jan 1 2018
    private int counter;

    public String getBits() {
    String bits = Integer.toBinaryString(nextCounterValue()) +
            Long.toBinaryString(Instant.now().toEpochMilli() - EPOCH_SEED);
        //System.out.println(bits);
        Long aLong = new BigInteger(bits, 2).longValue();
        return String.format("%014d",aLong);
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
    private String getEcsTaskDefinitionId() throws Exception {
        return "";
    }
}