package com.inttra.mercury.visibility.common.processor;

import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;

public interface StatusEventProcessor<T>  {
    void start();
    void stop();
    void process(T t) throws ProcessingException;
    boolean isEnabled();
}
