package com.inttra.mercury.base;

import com.google.inject.Module;

import java.util.Collection;
import java.util.List;

/**
 * Immutable configuration record for database settings in integration tests.
 * 
 * <p>
 * This configuration record holds all necessary settings for database
 * lifecycle management including MyBatis mappers, Guice modules, service names,
 * and database sharing preferences.
 * </p>
 * 
 * <h3>Usage Example:</h3>
 * 
 * <pre>
 * DatabaseConfig config = new DatabaseConfig(
 *         Arrays.asList(UserMapper.class, OrderMapper.class),
 *         Arrays.asList(new TestModule()),
 *         Arrays.asList("USER_SERVICE", "ORDER_SERVICE"),
 *         true);
 * </pre>
 * 
 * @param mappers           Collection of MyBatis mapper classes to be
 *                          configured
 * @param modules           Collection of Guice modules to be included in the
 *                          injector
 * @param services          List of service names for database migration
 * @param useSharedDatabase Flag indicating whether to use shared database
 *                          instance
 * 
 * @author Mercury Team
 * @since 1.0
 */
public record DatabaseConfig(
        Collection<Class<?>> mappers,
        Collection<Module> modules,
        List<String> services,
        boolean useSharedDatabase) {

    /**
     * Compact constructor with validation and defensive copying.
     */
    public DatabaseConfig {
        mappers = mappers != null ? List.copyOf(mappers) : List.of();
        modules = modules != null ? List.copyOf(modules) : List.of();
        services = services != null ? List.copyOf(services) : List.of();
    }
}