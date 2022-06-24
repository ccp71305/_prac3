package com.inttra.mercury.booking.cargoscreen.processor;


import com.inttra.mercury.booking.cargoscreen.processor.exception.ProcessingException;

public interface Processor<T>  {
    void start();
    void stop();
    void process(T t) throws ProcessingException;
    boolean isEnabled();
}
