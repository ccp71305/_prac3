package com.inttra.mercury.aliases;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.AliasesDao;
import com.inttra.mercury.aliases.resource.AliasesResource;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.GenericType;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class AliasesResourceEndpointTest {
    private final AliasesDao dao = mock(AliasesDao.class);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new AliasesResource(dao))
            .build();

    @Test
    public void shouldGetAliasIfExists() {
        given(dao.getAlias(OwnerEntityType.PARTICIPANT, 1, "my secret alias"))
                .willReturn(new Alias());

        // when
        Alias resp = resources.client().target("/aliases/participant/1/my secret alias")
                .request().get(Alias.class);

        // then
        assertThat(resp).isNotNull();
    }

    @Test
    public void should404IfDoesNotExist() {
        assertThatThrownBy(() -> resources.client()
                .target("/aliases/participant/1/non existing alias")
                .request().get(Alias.class))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("HTTP 404 Not Found");
    }

    @Test
    public void shouldQueryAliases() {
        given(dao.queryAliases(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3))
                .willReturn(Arrays.asList(new Alias(), new Alias()));

        // when
        List<Alias> resp = resources.client().target("/aliases/search?ownerType=participant&ownerId=1&refType=location&refId=3")
                .request().get(new GenericType<List<Alias>>() {
                });

        // then
        assertThat(resp).isNotNull();
        assertThat(resp).hasSize(2);
    }
}
