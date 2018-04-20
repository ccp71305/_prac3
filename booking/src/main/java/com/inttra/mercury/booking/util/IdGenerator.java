package com.inttra.mercury.booking.util;
import javax.inject.Singleton;
import java.time.Instant;
import java.util.Random;

/**
 * @author Prabhdeep Gill
 */
@Singleton
public class IdGenerator {
    private final int COUNTER_UPPERBOUND = 1000;
    private final long EPOCH_SEED = 1514768400000L;// Epoch(seconds)value of Jan 1 2018
    private long counter;
    private long rand;
    //private long lastTimestamp;

    public synchronized String getUniqueId() {
        long currentTimestamp = Instant.now().toEpochMilli();

        if (counter < COUNTER_UPPERBOUND) {
            counter++;

/*            while (counter == COUNTER_UPPERBOUND - 1 &&  lastTimestamp == currentTimestamp) {
                currentTimestamp = Instant.now().toEpochMilli();
            }*/
        } else {
            counter = 0L;
        }
        long bits = getEcsTaskDefinitionId()<< 54
            |(currentTimestamp - EPOCH_SEED) << 14
            |counter << 4;

        //lastTimestamp = Instant.now().toEpochMilli();
        //System.out.println(calculateCheckDigit(bits).toString());
        return calculateCheckDigit(bits).toString();
    }

    // get ECS instance specific Id from data Store {max value 255}
    private long getEcsTaskDefinitionId() {
        // To do - store unique number per task id, for now random
        Random random = new Random();
        return random.nextInt(255) + 1;
    }

    // write code for check digit using DAMM method
    private Long calculateCheckDigit(Long longID) {
        // To do
        return longID;
    }
}