package com.inttra.mercury.booking.util;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Instant;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @author Prabhdeep Gill, Xin Wang
 * Id Generator class is used to generate a unique Id comprising 17 digits. It is generated
 * based on combination of date Time in millisec which is number of millisec since Jan 1 2018.
 * A counter value between 0 and 1000 which recycles after hitting max (1000). A random number between
 * 0 and 255 is picked to represent ECS task id (this would be replaced with integer value from data store
 * which would map to each active instance in ECS).
 * Each of the above three section is converted to bit value and shift operators are used to assign a bit wise value
 * which is exactly 52 bits long, at the end this value is converted to decimal which comes out to be 17 decimal digits
 *
 * Explanation:
 *  11111111xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx - 8 bits shifted 44 , taken 8/52 - max 8 bits from ECS Task ID
    111111111001000100110010000101110010100010xxxxxxxxxx - 34 bits shifted 10, taken 42/52 - 34 bits from epoch time since Jan 1 2018
    1111111110010001001100100001011100101000101010101010 - 10 bits shifted 0,  taken 52/52  - Counter value between 1 and 1000
    convert to long from binary, 2^52 = 16 decimal digits, last digit (17th) is calculated as check digit based on previous 16 digits
 */
@Singleton
public class IdGenerator {
    private final int COUNTER_UPPERBOUND = 1024;
    private final long EPOCH_SEED = 1514768400000L;// Epoch(seconds)value of Jan 1 2018
    private AtomicLong counter = new AtomicLong(0);
    private TaskIdCheck taskIdCheck;
    private Long instanceId;

    @Inject
    public IdGenerator(TaskIdCheck taskIdCheck) {
        this.taskIdCheck = taskIdCheck;
        taskIdCheck.getTaskId();
    }

    public String getUniqueId() {
        long currentTimestamp = Instant.now().toEpochMilli();

        long c = counter.updateAndGet(x -> {
            if (x > COUNTER_UPPERBOUND) {
                return 0L;
            } else {
                return x +1;
            }
        });
        long bits = instanceId << 44
            |(currentTimestamp - EPOCH_SEED) << 10
            |c;
        return String.valueOf(bits);
    }

    // get ECS instance specific Id from data Store {max value 255}
    private void getEcsTaskDefinitionId() {
        // To do - store unique number per task id, for now random
        Random random = new Random();
        Integer id = random.nextInt(255) + 1;
                // To-do Insert id into dynamo db
        instanceId = Long.valueOf(id);
    }
}