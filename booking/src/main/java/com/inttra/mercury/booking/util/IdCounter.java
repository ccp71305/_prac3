package com.inttra.mercury.booking.util;

public class IdCounter {
    private static class Loader {
        static final IdCounter INSTANCE = new IdCounter();
    }
    private int counter = 0;
    private IdCounter() {}

    public static IdCounter getIdCounterInstance() {
        return Loader.INSTANCE;
    }

    public void setCounterValue()
    {
        if(this.counter < 100000)
        {
            this.counter++;
        } else {
            this.counter = 0;
        }
    }

    public int getIdCounterValue() {
        return counter;
    }
}