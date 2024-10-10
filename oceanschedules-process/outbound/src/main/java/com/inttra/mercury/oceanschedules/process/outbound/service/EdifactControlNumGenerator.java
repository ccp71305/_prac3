package com.inttra.mercury.oceanschedules.process.outbound.service;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.time.Instant;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Copied from booking
 * https://github.com/inttra/mercury-services/blob/develop/booking/src/main/java/com/inttra/mercury/booking/util/IdGenerator.java
 * <p>
 * Generates a random alphanumeric string (0-9, A-F), with a maximum length of 14 characters.
 * Max bits is 14 * 4 = 56 -> 4 bits ( hex) makes up a alphanumeric character.
 * <p>
 * The random string is generated based on a Task Id + timestamp + a Counter
 * Task Id -> provides a unique id for the java process -> 12 bits -> max 4095
 * Timestamp -> which is number of millisec since Jan 1 2018. -> 34 bits
 * Counter -> Provides uniques - when the timestamp and taskId are the same -> 10 bits -> max 1023
 * <p>
 * Explanation:
 * 111111111111XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX - 12 bits shifted 44
 * 1111111111111111111111111111111111111111111111XXXXXXXXXX - 34 bits shifted 10
 * 11111111111111111111111111111111111111111111111111111111 - 10 bits
 * convert to hex string
 * <p>
 */

@Singleton
public class EdifactControlNumGenerator {
    private final int COUNTER_UPPERBOUND = 1024;
    private final int TASK_UPPERBOUND = 4095;
    private final long EPOCH_SEED = 1514768400000L;// Epoch(seconds)value of Jan 1 2018
    private AtomicLong counter = new AtomicLong(0);

    @Inject
    public EdifactControlNumGenerator() {
    }

    public String getUniqueId() {
        long currentTimestamp = Instant.now().toEpochMilli();
        long c = counter.updateAndGet(x -> {
            if (x > COUNTER_UPPERBOUND) {
                return 0L;
            } else {
                return x + 1;
            }
        });
        long bits = random() << 44 | (currentTimestamp - EPOCH_SEED) << 10 | c;
        return Long.toHexString(bits);
    }

    private Long random() {
        return (new Random()).longs(1, TASK_UPPERBOUND + 1).findFirst().getAsLong();
    }
}