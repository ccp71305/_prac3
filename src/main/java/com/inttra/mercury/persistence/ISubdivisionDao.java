package com.inttra.mercury.persistence;


import com.inttra.mercury.model.subdivision.Subdivision;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;

/**
 * Interface for persisting Subdivision
 */
public interface ISubdivisionDao {

    /**
     * Adding new sub division
     * @param country
     * @return Subdivision
     * @throws IOException
     */
    Subdivision addNewSubdivision(Subdivision country) throws IOException;

    /**
     * Getting Subdivision by ID
     * @param id
     * @return Subdivision
     * @throws IOException
     */
    Subdivision getSubdivisionById(String id) throws IOException;

    /**
     * Getting Subdivision by Name
     * @param standardName
     * @return Subdivision
     * @throws IOException
     */
    List<Subdivision> getSubdivision(String standardName) throws IOException;
}
