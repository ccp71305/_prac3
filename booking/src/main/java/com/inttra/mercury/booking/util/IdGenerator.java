package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.config.BookingConfig;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * @author Prabhdeep Gill, Xin Wang
 * Id Generator class is used to generate a unique Id comprising 14-16 digits. It is generated
 * based on combination of date Time in millisec which is number of millisec since Jan 1 2018.
 * A counter value between 0 and 1000 which recycles after hitting max (1000). A random number between
 * 0 and 255 is picked to represent ECS task id  which maps to each active instance in ECS).
 * Each of the above three section is converted to bit value and shift operators are used to assign a bit wise value
 * which is exactly 52 bits long, at the end this value is converted to decimal which comes out to be 17 decimal digits
 *
 * Explanation:
 *  11111111xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx - 9 bits shifted 44 , taken 9/53 - max 9 bits from ECS Task ID
111111111001000100110010000101110010100010xxxxxxxxxx - 36 bits shifted 9, taken 45/53 - 36 bits from epoch time since Jan 1 2018
1111111110010001001100100001011100101000101010101010 - 8 bits shifted 0,  taken 53/53  - Counter value between 1 and 255
convert to long from binary, 2^53 = 16 decimal digits.
 */

@Singleton
public class IdGenerator {
    private final int COUNTER_UPPERBOUND = 255;
    public static final long EPOCH_SEED = 1514768400000L;// Epoch(seconds)value of Jan 1 2018
    private AtomicLong counter = new AtomicLong(0);
    private TaskIdGenerator taskIdGenerator;
    private Map<String, List<String>> smallInttraRefConfig;

    @Inject
    public IdGenerator(TaskIdGenerator taskIdGenerator, BookingConfig config) {
        this.taskIdGenerator = taskIdGenerator;
        smallInttraRefConfig = config == null ? null :config.getInttraRefConfig();
    }

    public String getUniqueId(String inttraCompanyId) {
        return getUniqueId(Instant.now().toEpochMilli(), inttraCompanyId);
    }

    String getUniqueId(long currentTimestamp, String inttraCompanyId) {
        long c = counter.updateAndGet(x -> {
            if (x > COUNTER_UPPERBOUND) {
                return 0L;
            } else {
                return x + 1;
            }
        });
        long bits;
        if (inttraCompanyId != null && smallInttraRefConfig.size() > 0 && smallInttraRefConfig.get("carrierCompanyIds").contains(inttraCompanyId)) {
            bits = taskIdGenerator.getRandomId() << 35 |(currentTimestamp - EPOCH_SEED);
        } else {
            bits = taskIdGenerator.getRandomId() << 44 | (currentTimestamp - EPOCH_SEED) << 9 | c;
        }
        return String.valueOf(bits);
    }

    /**
     * Recover the timestamp value (expressed in 1/1/1970 epoch milliseconds) used to create a unique id.
     */
    public static final long extractTimestamp(String uniqueId) {
        long bits = Long.parseLong(uniqueId);
        long mask = (long)Math.pow(2, 44) - 1;
        long result = (bits & mask) >>> 9;
        return result + EPOCH_SEED;
    }

}