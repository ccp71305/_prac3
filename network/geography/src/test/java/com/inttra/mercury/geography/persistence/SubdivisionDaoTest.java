package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;


/**
 * SubdivisionDaoTest - Test for Country Resource Persistence via ISubdivisionDao
 */
@Category(IntegrationTest.class)
public class SubdivisionDaoTest {

    private static SubdivisionDao persistenceLayer;
    private static List<Integer> subdivisionIds = null;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(SubdivisionMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(SubdivisionDao.class);
        subdivisionIds = new ArrayList<>();
    }

    @AfterClass
    public static void after() {
        for (Integer subdivisionId : subdivisionIds) {
            persistenceLayer.deleteSubdivision(subdivisionId);
        }
    }


    /**
     * Unit test for adding Sub Division
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void addNewSubdivision() throws IOException, ParseException {
        Subdivision subdivision1 = addSubdivision();

        Subdivision subdivision = getSubdivision(subdivision1.getId());

        assertEquals(subdivision.getStandardName(), "New Jersey");
        assertEquals(subdivision.getIdentifiers().size(), 1);
        assertEquals(subdivision.getAka().size(), 1);
        assertEquals(subdivision.getIdentifiers().get(0).getValue(), "NJ");
        assertEquals(subdivision.getAka().get(0).getValue(), "New J");
    }

    private Subdivision addSubdivision() throws IOException, ParseException {
        GeographyIdentifier<SubdivisionIdentifierType> subdivisionIdentifierTypeIdentifier = new GeographyIdentifier<SubdivisionIdentifierType>();
        subdivisionIdentifierTypeIdentifier.setValue("NJ");
        subdivisionIdentifierTypeIdentifier.setType(SubdivisionIdentifierType.ISO3166_2);

        List<GeographyIdentifier<SubdivisionIdentifierType>> identifierList = new ArrayList<GeographyIdentifier<SubdivisionIdentifierType>>();
        identifierList.add(subdivisionIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("New J");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        Subdivision subdivision =
              persistenceLayer.addNewSubdivision(Subdivision.builder().countryReference(1)
              .standardName("New Jersey")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );
        subdivisionIds.add(subdivision.getId());
        return  subdivision;
    }

    /**
     * Unit test for getting Subdivision resource by id
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getSubdivisionById() throws IOException, ParseException {
        Subdivision subdivision1 = addSubdivision();

        Subdivision subdivision = getSubdivision(subdivision1.getId());
        assertEquals(subdivision.getStandardName(), "New Jersey");
        assertEquals(subdivision.getIdentifiers().size(), 1);
        assertEquals(subdivision.getAka().size(), 1);
        assertEquals(subdivision.getIdentifiers().get(0).getValue(), "NJ");
        assertEquals(subdivision.getAka().get(0).getValue(), "New J");
    }

    private Subdivision getSubdivision(int id) throws IOException, ParseException {
        return (Subdivision) persistenceLayer.getSubdivisionById(id);
    }

    /**
     * Unit test for getting Subdivision resource by Standard Name
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getSubdivision() throws IOException, ParseException {
        persistenceLayer.addNewSubdivision(Subdivision.builder().countryReference(1).standardName("Subdivision").build());

        List<Subdivision> subdivisions = persistenceLayer.getSubdivision(Subdivision.builder().standardName("Subdivision").countryReference(1).build());
        assertEquals(subdivisions.get(0).getStandardName(), "Subdivision");
    }

    @Test
    public void upsertSubdivision() throws IOException, ParseException {
        Subdivision subdivision1 = addSubdivision();

        subdivision1.setStandardName("New York");

        Subdivision subdivision = persistenceLayer.upsertSubdivision(subdivision1);

        assertEquals(subdivision.getStandardName(), "New York");
        assertEquals(subdivision.getIdentifiers().size(), 1);
        assertEquals(subdivision.getAka().size(), 1);
        assertEquals(subdivision.getIdentifiers().get(0).getValue(), "NJ");
        assertEquals(subdivision.getAka().get(0).getValue(), "New J");
    }

    @Test
    public void deleteSubdivision() throws IOException, ParseException {
        Subdivision subdivision1 = addSubdivision();

        int result = persistenceLayer.deleteSubdivision(subdivision1.getId());

        assertEquals(1, result);
    }

}
