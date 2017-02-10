package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.ISubdivisionDao;
import java.io.IOException;


public class SubdivisionDaoImpl extends AbstractDao<Subdivision> implements ISubdivisionDao {
  private static final String MONGODB_Collection = "Subdivision";


  @Inject
  public SubdivisionDaoImpl(ITransact transact) {
    super(transact);
  }

  @Override
  String getCollection() {
    return MONGODB_Collection;
  }

  /**
   *
   * @param id
   *
   * @return
   */
  public Subdivision getSubdivisionById(final String id) throws IOException {
    return getItemById(id, Subdivision.class);
  }

  @Override
  public Subdivision getSubdivision(String standardName) throws IOException {
    return null; // TODO: Implement this.
  }

  public Subdivision addNewSubdivision(Subdivision subdivision) throws IOException {
    return addNewItem(subdivision);
  }
}
