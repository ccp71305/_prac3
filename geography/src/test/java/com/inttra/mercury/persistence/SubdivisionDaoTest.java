package com.inttra.mercury.persistence;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.country.persistence.CountryDao;
import com.inttra.mercury.country.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.subdivision.model.Subdivision;
import com.inttra.mercury.subdivision.model.SubdivisionIdentifierType;
import com.inttra.mercury.subdivision.persistence.SubdivisionDao;
import com.inttra.mercury.subdivision.persistence.mapper.aurora.SubdivisionMapper;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


/**
 * SubdivisionDaoTest - Test for Country Resource Persistence via ISubdivisionDao
 */
@Category(IntegrationTest.class)
public class SubdivisionDaoTest {

    private static SubdivisionDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(SubdivisionMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(SubdivisionDao.class);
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
        Identifier<SubdivisionIdentifierType> subdivisionIdentifierTypeIdentifier = new Identifier<SubdivisionIdentifierType>();
        subdivisionIdentifierTypeIdentifier.setValue("NJ");
        subdivisionIdentifierTypeIdentifier.setType(SubdivisionIdentifierType.ISO3166_2);

        List<Identifier<SubdivisionIdentifierType>> identifierList = new ArrayList<Identifier<SubdivisionIdentifierType>>();
        identifierList.add(subdivisionIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("New J");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        return persistenceLayer.addNewSubdivision(Subdivision.builder().countryReference(1)
              .standardName("New Jersey")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );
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

        List<Subdivision> subdivisions = persistenceLayer.getSubdivision(Subdivision.builder().standardName("Subdivision").build());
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
