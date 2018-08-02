package com.inttra.mercury.rates.infrastructure.aliases.location;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.rates.infrastructure.LocationAliasProvider;
import org.junit.Before;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class StubLocationAliasProviderTest {
    private LocationAliasProvider locationAliasProvider;
    private static String ALIAS = "USNYC";
    private static Integer ID = 10;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new AbstractModule() {
            @Override
            protected void configure() {
                bind(LocationAliasProvider.class).to(StubLocationAliasProvider.class);
            }
        });

        locationAliasProvider = injector.getInstance(LocationAliasProvider.class);
    }

    @Test
    public void shouldReturnSameLocationAsAlias() {
        //given
        //when
        String location = locationAliasProvider.getLocationByAlias(ID, ALIAS);

        //then
        assertThat(location).isEqualTo(ALIAS);
    }
}