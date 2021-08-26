package com.inttra.mercury.visibility.inbound.service;

import java.io.IOException;

@FunctionalInterface
public interface CheckedTriFunction<S, T, U, R> {
    R apply(S var1, T var2, U var3) throws IOException;
}
