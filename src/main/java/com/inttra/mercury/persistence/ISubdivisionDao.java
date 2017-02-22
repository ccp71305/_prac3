package com.inttra.mercury.persistence;


import com.inttra.mercury.model.subdivision.Subdivision;

import java.io.IOException;
import java.text.ParseException;

public interface ISubdivisionDao {

  Subdivision addNewSubdivision(Subdivision country) throws IOException, ParseException;

  Subdivision getSubdivisionById(String id) throws IOException, ParseException;

  Subdivision getSubdivision(String standardName) throws IOException, ParseException;
}
