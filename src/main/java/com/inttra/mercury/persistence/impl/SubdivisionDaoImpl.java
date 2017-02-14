package com.inttra.mercury.persistence.impl;

import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.ISubdivisionDao;

import java.io.IOException;
import java.util.UUID;


public class SubdivisionDaoImpl implements ISubdivisionDao {

  @Override
  public Subdivision addNewSubdivision(Subdivision country) throws IOException {
    return null; // TODO: Implement this.
  }

  @Override
  public Subdivision getSubdivisionByGuid(UUID guid) throws IOException {
    return null; // TODO: Implement this.
  }

  @Override
  public Subdivision getSubdivision(String standardName) throws IOException {
    return null; // TODO: Implement this.
  }
}
