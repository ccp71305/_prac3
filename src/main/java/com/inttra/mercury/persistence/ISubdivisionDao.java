package com.inttra.mercury.persistence;


import com.inttra.mercury.model.subdivision.Subdivision;

import java.io.IOException;
import java.text.ParseException;

/**
 * Interface for persisting Subdivision
 */
public interface ISubdivisionDao {

    /**
     * Method for adding new sub division
     * @param country
     * @return Subdivision
     * @throws IOException
     * @throws ParseException
     */
    Subdivision addNewSubdivision(Subdivision country) throws IOException, ParseException;

    /**
     * Method for getting Subdivision by ID
     * @param id
     * @return Subdivision
     * @throws IOException
     * @throws ParseException
     */
    Subdivision getSubdivisionById(String id) throws IOException, ParseException;

    /**
     * Method for getting Subdivision by Name
     * @param standardName
     * @return Subdivision
     * @throws IOException
     * @throws ParseException
     */
    Subdivision getSubdivision(String standardName) throws IOException, ParseException;
}
