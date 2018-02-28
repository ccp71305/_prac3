package com.inttra.mercury.booking.util;
import java.time.Instant;

/**
 * This class generates ).
 *
 * <p>For example, the class below generates unique identifiers local to each
 * thread.
 * A thread's id is assigned the first time it invokes {@code ThreadId.get()}
 * and remains unchanged on subsequent calls.
 * <pre>
 *
 *     // Returns the current thread's unique ID, assigning it if necessary
 *     public static int get() {
 *         return threadId.get();
 *     }
 *
 *
 * @author  Xin Wang and Prabhdeep Gill
 */
public class IdGenerator {
    private Integer counter;

    public String generateNextId() throws Exception {
        long threadId = Thread.currentThread().getId();
        return getEpochTime()+ String.format("%05d",threadId) + String.format("%03d",nextCounterValue());
    }

    private int nextCounterValue()
    {
        if(counter < 999) {
            counter++;
        }
        else {
            counter = 0;
        }
        return counter;
    }
    // get epoch time in milli sec as 13 chars
    private String getEpochTime() throws Exception {
        Long ts = Instant.now().toEpochMilli();
        return ts.toString();
    }
    // get ECS instance specific Id from data Store
    private String getEcsTaskDefinitionId() throws Exception {
        return "";
    }
}