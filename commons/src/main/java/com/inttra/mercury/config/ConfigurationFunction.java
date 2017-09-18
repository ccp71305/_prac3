package com.inttra.mercury.config;

import java.util.function.Function;

/**
 *
 */
@FunctionalInterface
public interface ConfigurationFunction<T extends ApplicationConfiguration, Module> extends Function<T, Module> {

}
