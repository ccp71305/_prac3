package com.inttra.mercury.cam.core.repository;

public interface HeaderKeyFactory<T> {
    String createHeaderHashKey(T entity);
}
