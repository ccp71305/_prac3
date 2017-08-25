package com.inttra.mercury.geography.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test Class for Subdivision Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class SubdivisionResourceTest {
    private static final SubdivisionDao mockSubdivisionDao = mock(SubdivisionDao.class);

    private static SubdivisionResource instance;

    private static Subdivision expectedSubdivisionResult = null;
    private static List<Subdivision> expectedSubdivisionResultList = null;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(SubdivisionMapper.class),
          Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );

    @BeforeClass
    public static void before() throws IOException {
        instance = databaseRule.getInstance(SubdivisionResource.class);

        instance = new SubdivisionResource(mockSubdivisionDao);

        GeographyIdentifier<SubdivisionIdentifierType> subdivisionIdentifierTypeIdentifier = new GeographyIdentifier<SubdivisionIdentifierType>();
//        subdivisionIdentifierTypeIdentifier.setId(identifier_id);
        subdivisionIdentifierTypeIdentifier.setValue("NJ");
        subdivisionIdentifierTypeIdentifier.setType(SubdivisionIdentifierType.ISO3166_2);

        List<GeographyIdentifier<SubdivisionIdentifierType>> identifierList = new ArrayList<>();
        identifierList.add(subdivisionIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("New J");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        expectedSubdivisionResult = Subdivision.builder().id(1)
              .standardName("New Jersey")
              .countryReference(1)
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build();

        expectedSubdivisionResultList = new ArrayList<Subdivision>();
        expectedSubdivisionResultList.add(expectedSubdivisionResult);
        expectedSubdivisionResultList.add(expectedSubdivisionResult);

        when(mockSubdivisionDao.getSubdivisionById(eq(1)))
              .thenReturn(expectedSubdivisionResult);
        when(mockSubdivisionDao.getSubdivision(eq(Subdivision.builder().standardName("New Jersey").identifiers(new ArrayList<>()).aka(new ArrayList<Aka>()).build())))
              .thenReturn(expectedSubdivisionResultList);
        when(mockSubdivisionDao.addNewSubdivision(eq(expectedSubdivisionResult)))
              .thenReturn(expectedSubdivisionResult);

    }

    @Test
    public void addNewSubdivision() throws Exception {
        Subdivision subdivision = instance.addNewSubdivision(expectedSubdivisionResult);
        assertEquals(subdivision.getStandardName(), "New Jersey");
    }

    @Test
    public void getSubdivisionById() throws Exception {
        Subdivision subdivision = (Subdivision) instance.getSubdivisionById(1);
        assertEquals(subdivision.getStandardName(), "New Jersey");
    }

    @Test
    public void getSubdivision() throws Exception {
        instance.addNewSubdivision(expectedSubdivisionResult);
        List<Subdivision> subdivision = instance.getSubdivision(expectedSubdivisionResult.getStandardName(), 0, null, null, null, null, null);
        assertEquals(subdivision.get(0).getStandardName(), expectedSubdivisionResult.getStandardName());
    }

}