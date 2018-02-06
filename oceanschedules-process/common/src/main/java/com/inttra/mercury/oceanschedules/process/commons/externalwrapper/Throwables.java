package com.inttra.mercury.oceanschedules.process.commons.externalwrapper;

public class Throwables {

    public static class ExceptionWrapper extends Exception {
        ExceptionWrapper(Throwable cause) {
            super(cause);
        }
    }

    public static Exception wrap(Throwable throwable) {
        return new ExceptionWrapper(throwable);
    }

    public static Throwable unwrap(Throwable throwable) {
        Throwable wrapper = throwable;
        while (wrapper != null) {
            if (ExceptionWrapper.class.isInstance(wrapper)) {
                return wrapper.getCause();
            }
            wrapper = wrapper.getCause();
        }

        return throwable;
    }
}
