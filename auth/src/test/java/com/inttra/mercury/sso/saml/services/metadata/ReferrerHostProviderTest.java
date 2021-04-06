package com.inttra.mercury.sso.saml.services.metadata;

        import com.inttra.mercury.auth.persistence.SamlMetadataDao;
        import com.inttra.mercury.sso.saml.model.EntityReferrer;
        import com.inttra.mercury.sso.saml.model.SAMLMetadata;
        import org.junit.Assert;
        import org.junit.Before;
        import org.junit.Test;

        import java.util.Arrays;
        import java.util.Set;

        import static org.mockito.Mockito.mock;
        import static org.mockito.Mockito.when;

public class ReferrerHostProviderTest {

  private SamlMetadataDao metadataDao;
  private ReferrerHostProvider referrerHostProvider;

  @Before
  public void setUp() throws Exception {

    metadataDao = mock(SamlMetadataDao.class);
    referrerHostProvider = new ReferrerHostProvider(metadataDao);

  }

  @Test
  public void getAllEntityReferrers() {

    SAMLMetadata samlMetadata = SAMLMetadata.builder()
            .referrerHostList(Arrays.asList("e2open.com", "cloudlogistics.com"))
            .activeFlag(true)
            .build();
    when(metadataDao.findAll()).thenReturn(Arrays.asList(samlMetadata));
    Set<EntityReferrer> referrerHostSet = referrerHostProvider.getAllEntityReferrers();
    Assert.assertNotNull(referrerHostSet);
    Assert.assertEquals(1, referrerHostSet.size());
  }
}
