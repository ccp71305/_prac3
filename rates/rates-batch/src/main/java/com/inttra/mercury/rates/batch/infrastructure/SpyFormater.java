package com.inttra.mercury.rates.batch.infrastructure;

public interface SpyFormater<T> {

    String formatItem(String originalFileName, T item);
}
