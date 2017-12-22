package com.inttra.mercury.cam.core.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import lombok.Data;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AuditServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2017-12-21T10:15:30.00Z"), ZoneOffset.UTC);

    private static final String LOGIN = "someLogin";
    private static final String FIRST_NAME = "Firstname";
    private static final String LAST_NAME = "Lastname";
    private static final String CREATOR = "creator";

    @Mock
    private User user;
    @Mock
    private InttraPrincipal principal;
    @Mock
    private InttraSecurityContext userContextMock;

    private AuditService auditService;

    @Before
    public void setUp() throws Exception {
        initUser(LOGIN, FIRST_NAME, LAST_NAME);
        initPrincipal(LOGIN);

        given(userContextMock.tryGetCurrentUser()).willReturn(Optional.of(user));
        auditService = new AuditService(CLOCK, userContextMock);
    }

    @Test
    public void shouldFillAuditInfoWithUserLogin() {
        //given
        initUser(LOGIN, null, null);

        final TestObject auditable = new TestObject();

        //when
        auditService.fillAuditInfo(auditable);

        //then
        assertThat(auditable.getAudit().getCreatedBy()).isEqualTo(LOGIN);
        assertThat(auditable.getAudit().getLastModifiedBy()).isEqualTo(LOGIN);
    }

    @Test
    public void shouldFillAuditInfoWithUserFullName() {
        //given
        final TestObject auditable = new TestObject();

        //when
        auditService.fillAuditInfo(auditable);

        //then
        assertThat(auditable.getAudit().getCreatedBy()).isEqualTo(FIRST_NAME + " " + LAST_NAME);
        assertThat(auditable.getAudit().getLastModifiedBy()).isEqualTo(FIRST_NAME + " " + LAST_NAME);
    }

    @Test
    public void shouldFillAuditInfoWithFirstNameOnly() {
        //given
        initUser(LOGIN, FIRST_NAME, null);
        final TestObject auditable = new TestObject();

        //when
        auditService.fillAuditInfo(auditable);

        //then
        assertThat(auditable.getAudit().getCreatedBy()).isEqualTo(FIRST_NAME);
        assertThat(auditable.getAudit().getLastModifiedBy()).isEqualTo(FIRST_NAME);
    }

    @Test
    public void shouldUsePrincipalNameIfUserIsNotInContext() {
        //given
        given(userContextMock.tryGetCurrentUser()).willReturn(Optional.empty());
        final TestObject auditable = new TestObject();

        //when
        auditService.fillAuditInfo(auditable);

        //then
        assertThat(auditable.getAudit().getCreatedBy()).isEqualTo(LOGIN);
        assertThat(auditable.getAudit().getLastModifiedBy()).isEqualTo(LOGIN);
    }


    @Test
    public void shouldUpdateAuditInfo() {
        //given
        String originalUserName = "original creator";
        LocalDateTime originalDate = LocalDateTime.of(2016, 12, 20, 10, 30, 25);

        Audit existingAudit = createAudit(originalUserName, originalDate);

        final TestObject auditable = new TestObject();
        auditable.setAudit(existingAudit);

        //when
        auditService.fillAuditInfo(auditable);

        //then
        Audit actual = auditable.getAudit();
        assertThat(actual.getCreatedBy()).isEqualTo(originalUserName);
        assertThat(actual.getCreatedDateUtc()).isEqualTo(originalDate);
        assertThat(actual.getLastModifiedBy()).isEqualTo(FIRST_NAME + " " + LAST_NAME);
        assertThat(actual.getLastModifiedDateUtc()).isEqualTo(LocalDateTime.now(CLOCK));
    }

    @Test
    public void shouldGenerateNewAuditObject() {
        // given
        final TestObject auditable = new TestObject();

        // when
        final Audit audit = auditService.generateAuditOld(auditable, user);

        // then
        assertThat(audit).isNotNull();

        assertThat(audit.getLastModifiedDateUtc())
                .isNotNull()
                .isEqualTo(audit.getCreatedDateUtc());

        assertThat(audit.getLastModifiedBy())
                .isNotNull()
                .isEqualTo(audit.getCreatedBy())
                .isEqualTo(LOGIN);
    }

    @Test
    public void shouldGenerateObject_withUpdatedModifiedByAndDateFields() {
        // given
        given(user.getName()).willReturn(LOGIN);

        final TestObject auditable = new TestObject();
        final Audit previousAudit = Audit.builder()
                .createdDateUtc(LocalDateTime.MIN)
                .createdBy(CREATOR).build();
        auditable.setAudit(previousAudit);

        // when
        final Audit audit = auditService.generateAuditOld(auditable, user);

        // then
        assertThat(audit).isNotNull();
        assertThat(audit.getLastModifiedDateUtc())
                .isNotNull()
                .isNotEqualTo(previousAudit.getLastModifiedDateUtc());
        assertThat(audit.getLastModifiedBy())
                .isNotNull()
                .isNotEqualTo(previousAudit.getLastModifiedBy())
                .isNotEqualTo(audit.getCreatedBy())
                .isEqualTo(LOGIN);
        assertThat(audit.getCreatedBy()).isEqualTo(CREATOR);
    }

    private Audit createAudit(String originalUserName, LocalDateTime originalDate) {
        Audit audit = new Audit();
        audit.setCreatedBy(originalUserName);
        audit.setLastModifiedBy(originalUserName);
        audit.setCreatedDateUtc(originalDate);
        audit.setLastModifiedDateUtc(originalDate);
        return audit;
    }

    private void initUser(String login, String firstName, String lastName) {
        given(user.getName()).willReturn(login);
        given(user.getLoginName()).willReturn(login);
        given(user.getFirstName()).willReturn(firstName);
        given(user.getSurName()).willReturn(lastName);
    }

    private void initPrincipal(String login) {
        given(principal.getName()).willReturn(login);
        given(userContextMock.tryGetCurrentPrincipal()).willReturn(Optional.of(principal));
    }

    @Data
    private static class TestObject implements Auditable {



        private Audit audit;
    }
}