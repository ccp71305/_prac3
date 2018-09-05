package com.inttra.mercury.cam.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Collections;
import java.util.List;

@Data
@AllArgsConstructor
public class PaginatedResult<T> {
    private final List<T> items;
    private final Long count;

    public static <T> PaginatedResult<T> empty() {
        return new PaginatedResult<>(Collections.emptyList(), 0L);
    }
}
