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
import javax.ws.rs.client.Entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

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
        Alias resp = resources.client().target("/alias/participant/1/location")
                .queryParam("alias", "my secret alias")
                .request().get(Alias.class);

        // then
        assertThat(resp).isNotNull();
    }

    @Test
    public void should404IfAliasDoesNotExist() {
        assertThatThrownBy(() -> resources.client()
                .target("/alias/participant/1/location")
                .queryParam("alias", "non existing alias")
                .request().get(Alias.class))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("HTTP 404 Not Found");
    }

    @Test
    public void shouldReturnBadRequestIfInvalidParameters() {
        assertThatThrownBy(() -> resources.client()
                .target("/alias/participant/1/UnknownEntityTypeHere") // is not value of ref enum
                .queryParam("alias", "participant")
                .request().get(Alias.class))
                .isExactlyInstanceOf(BadRequestException.class)
                .hasMessage("HTTP 400 Bad Request");

        assertThatThrownBy(() -> resources.client()
                .target("/alias/UnknownEntityTypeHere/1/location") // is not value of owner enum
                .queryParam("alias", "participant")
                .request().get(Alias.class))
                .isExactlyInstanceOf(BadRequestException.class)
                .hasMessage("HTTP 400 Bad Request");


        assertThatThrownBy(() -> resources.client()
                .target("/alias/participant/1/location")
                .queryParam("refId", "0") // incorrect id
                .request().get(Alias.class))
                .isExactlyInstanceOf(BadRequestException.class)
                .hasMessage("HTTP 400 Bad Request");
    }

    @Test
    public void shouldQueryPrimaryAlias() {
        given(dao.getPrimaryAlias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3))
                .willReturn(new Alias());

        // when
        Alias resp = resources.client().target("/alias/participant/1/location")
                .queryParam("refId", "3")
                .request().get(Alias.class);

        // then
        assertThat(resp).isNotNull();
    }

    @Test
    public void shouldAddNewAlias() {
        given(dao.upsert(any(Alias.class))).willReturn(new Alias());

        // when
        Alias newAlias = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "ABC", true);
        Alias responseAlias = resources.client().target("/alias")
                .request().post(Entity.json(newAlias), Alias.class);

        // then
        verify(dao).upsert(any(Alias.class));
        assertThat(responseAlias).isNotNull();
    }

    @Test
    public void shouldUpdateAlias() {
        given(dao.upsert(any(Alias.class))).willReturn(new Alias());

        // when
        Alias newAlias = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "ABC", true);
        Alias responseAlias = resources.client().target("/alias/100")
                .request().put(Entity.json(newAlias), Alias.class);

        // then
        verify(dao).upsert(any(Alias.class));
        assertThat(responseAlias).isNotNull();
    }

    @Test
    public void should404IfNoAliasesBetweenExist() {
        assertThatThrownBy(() -> resources.client()
                .target("/alias/participant/1/location")
                .queryParam("refId", "100000")
                .request().get(Alias.class))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("HTTP 404 Not Found");
    }
}
