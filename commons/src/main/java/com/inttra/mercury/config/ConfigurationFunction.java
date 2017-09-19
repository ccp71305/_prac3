package com.inttra.mercury.config;

import java.util.function.BiFunction;

/**
 *
 */
@FunctionalInterface
public interface ConfigurationFunction<T extends ApplicationConfiguration, Environment, Module>
        extends BiFunction<T, Environment,  Module> {

}
