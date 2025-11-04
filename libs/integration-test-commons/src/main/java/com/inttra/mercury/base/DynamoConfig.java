package com.inttra.mercury.base;

import java.util.List;

/**
 * Immutable configuration record for DynamoDB settings in integration tests.
 * 
 * <p>
 * This configuration record manages DynamoDB-specific settings including
 * enablement flag and table definitions for shared DynamoDB instances.
 * </p>
 * 
 * <h3>Usage Example:</h3>
 * 
 * <pre>
 * DynamoConfig config = new DynamoConfig(
 *         true,
 *         Arrays.asList(UserTable.class, OrderTable.class));
 * </pre>
 * 
 * @param enabled Flag indicating whether DynamoDB support is enabled
 * @param tables  List of DynamoDB table classes to be created and managed
 * 
 * @author Mercury Team
 * @since 1.0
 */
public record DynamoConfig(
        boolean enabled,
        List<Class<?>> tables) {

    /**
     * Compact constructor with validation and defensive copying.
     */
    public DynamoConfig {
        tables = tables != null ? List.copyOf(tables) : List.of();
    }
}