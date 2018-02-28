package com.inttra.mercury.booking.util;

import com.google.inject.Singleton;

import java.math.BigInteger;
import java.net.InetAddress;
import java.time.Instant;
import java.util.HashMap;

@Singleton

public class IdGenerator {
    private HashMap<Long,Integer> counter = new HashMap<>();

    public String generateNextId() throws Exception {
        long threadId = Thread.currentThread().getId();
        return getInstanceName() + getEpochTime()+ String.format("%03d",threadId) + String.format("%03d",nextCounterValue(threadId));
    }
    //Get instance name of AWS Container where API is running - hash it to 10 digit integer.
    //Substring to keep only 5 characters
    private String getInstanceName() throws Exception {
        return InetAddress.getLocalHost()
                .getHostAddress().toString();//.getBytes())).substring(0,5);
    }

    private int nextCounterValue(long threadId)
    {
        if(counter.containsKey(threadId) && counter.get(threadId) <999) {
            counter.put(threadId,counter.get(threadId)+1);
        }
        else {
            counter.put(threadId,0);
        }
        return counter.get(threadId);
    }
    // get epoch time in milli sec as 13 chars
    private String getEpochTime() throws Exception {
        Long ts = Instant.now().toEpochMilli();
        return ts.toString();
    }
}