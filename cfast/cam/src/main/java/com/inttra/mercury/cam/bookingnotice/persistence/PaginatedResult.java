package com.inttra.mercury.cam.bookingnotice.persistence;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public final class PaginatedResult<T> {
    private T result;

    private String cursorNextPage;
    private boolean hasNextPage;
}
