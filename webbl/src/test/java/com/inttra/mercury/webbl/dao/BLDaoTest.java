package com.inttra.mercury.webbl.dao;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.webbl.model.BLVersion;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class BLDaoTest {

    @SuppressWarnings("unchecked")
    private final DatabaseRepository<BLVersion, DefaultCompositeKey<String, String>> repository =
            mock(DatabaseRepository.class);

    @Test
    public void testLoadBL() {
        when(repository.query(any(QuerySpec.class)))
                .thenReturn(List.of(BLVersion.builder().build()));

        BLDao dao = new BLDao(repository);
        List<BLVersion> versions = dao.load("1");
        assertThat(versions).isNotNull().isNotEmpty();
        verify(repository).query(any(QuerySpec.class));
    }

    @Test
    public void testGetRepository() {
        BLDao dao = new BLDao(repository);
        assertThat(dao.getRepository()).isSameAs(repository);
    }
}