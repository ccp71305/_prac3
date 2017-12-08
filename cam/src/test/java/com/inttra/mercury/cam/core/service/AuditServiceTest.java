package com.inttra.mercury.cam.core.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import lombok.Data;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AuditServiceTest {

    private static final String LOGIN = "someLogin";
    private static final String CREATOR = "creator";
    
    @Mock
    private InttraPrincipal principal;

    private AuditService auditService = new AuditService();

    @Before
    public void setUp() throws Exception {
        given(principal.getName()).willReturn(LOGIN);
    }

    @Test
    public void shouldGenerateNewAuditObject() {
        // given
        final TestObject auditable = new TestObject();

        // when
        final Audit audit = auditService.generateAudit(auditable, principal);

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
        final TestObject auditable = new TestObject();
        final Audit previousAudit = Audit.builder()
                .createdDateUtc(LocalDate.MIN)
                .createdBy(CREATOR).build();
        auditable.setAudit(previousAudit);

        // when
        final Audit audit = auditService.generateAudit(auditable, principal);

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

    @Data
    private static class TestObject implements Auditable {
        private Audit audit;
    }
}