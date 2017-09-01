package com.inttra.mercury.oceanschedules.translator;

/**
 *
 *
 * @param <T>
 * @param <R>
 */
@FunctionalInterface
public interface TranslatorFunction<T, R> {

    public R translate(T dataList);

}
