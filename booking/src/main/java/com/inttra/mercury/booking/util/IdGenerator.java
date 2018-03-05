package com.inttra.mercury.booking.util;
import javax.inject.Singleton;
import java.math.BigInteger;
import java.time.Instant;
import java.util.HashMap;

/**
 * @author  Xin Wang and Prabhdeep Gill
 */
@Singleton
public class IdGenerator {
    private int counter;

    public String getBits() {
    String bits = Integer.toBinaryString(nextCounterValue()) +
            Long.toBinaryString(Instant.now().toEpochMilli());
        //System.out.println(bits);
        Long aLong = new BigInteger(bits, 2).longValue();
        return String.format("%018d",aLong);
    }

    private int nextCounterValue()
    {
        if(counter <99999) {
            counter++;
        }
        else {
            counter = 0;
        }
        return counter;
    }
    // get ECS instance specific Id from data Store
    private String getEcsTaskDefinitionId() throws Exception {
        return "";
    }
}