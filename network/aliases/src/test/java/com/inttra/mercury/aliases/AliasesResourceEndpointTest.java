package com.inttra.mercury.aliases;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.AliasesDao;
import com.inttra.mercury.aliases.resource.AliasesResource;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;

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
        given(dao.getAlias(OwnerEntityType.PARTICIPANT, 1, "my secret alias", ReferencedEntityType.LOCATION))
                .willReturn(new Alias());

        // when
        Alias resp = resources.client().target("/alias/key/location/my secret alias")
                .queryParam("owner", "participant")
                .queryParam("id", "1")
                .request().get(Alias.class);

        // then
        assertThat(resp).isNotNull();
    }

    @Test
    public void should404IfAliasDoesNotExist() {
        assertThatThrownBy(() -> resources.client()
                .target("/alias/key/location/non existing alias")
                .queryParam("owner", "participant")
                .queryParam("id", "1")
                .request().get(Alias.class))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("HTTP 404 Not Found");
    }

    @Test
    public void shouldReturnBadRequestIfInvalidParameters() {
        assertThatThrownBy(() -> resources.client()
                .target("/alias/key/UnknownEntityTypeHere/non existing alias") // is not value of ref enum
                .queryParam("owner", "participant")
                .queryParam("id", "1")
                .request().get(Alias.class))
                .isExactlyInstanceOf(BadRequestException.class)
                .hasMessage("HTTP 400 Bad Request");

        assertThatThrownBy(() -> resources.client()
                .target("/alias/key/location/non existing alias")
                .queryParam("owner", "UnknownEntityTypeHere") // is not value of owner enum
                .queryParam("id", "1")
                .request().get(Alias.class))
                .isExactlyInstanceOf(BadRequestException.class)
                .hasMessage("HTTP 400 Bad Request");


        assertThatThrownBy(() -> resources.client()
                .target("/alias/key/location/non existing alias")
                .queryParam("owner", "participant")
                .queryParam("id", "0") // incorrect id
                .request().get(Alias.class))
                .isExactlyInstanceOf(BadRequestException.class)
                .hasMessage("HTTP 400 Bad Request");
    }

    @Test
    public void shouldQueryAliases() {
        given(dao.getPrimaryAlias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3))
                .willReturn(new Alias());

        // when
        Alias resp = resources.client().target("/alias/value/location/3")
                .queryParam("owner", "participant")
                .queryParam("id", "1")
                .request().get(Alias.class);

        // then
        assertThat(resp).isNotNull();
    }

    @Test
    public void should404IfNoAliasesBetweenExist() {
        assertThatThrownBy(() -> resources.client()
                .target("/alias/value/location/3")
                .queryParam("owner", "participant")
                .queryParam("id", "1")
                .request().get(Alias.class))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("HTTP 404 Not Found");
    }
}
