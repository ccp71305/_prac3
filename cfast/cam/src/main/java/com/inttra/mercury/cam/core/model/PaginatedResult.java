package com.inttra.mercury.cam.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaginatedResult<T> {
    private List<T> items;
    private Long count;

    public static <T> PaginatedResult<T> empty() {
        return new PaginatedResult<>(Collections.emptyList(), 0L);
    }
}
