package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.persistence.IPersistenceLayer;
import com.inttra.mercury.persistence.impl.PersistenceLayerImpl;


public class AppInjector extends AbstractModule {

  protected void configure() {
    bind(IPersistenceLayer.class).to(PersistenceLayerImpl.class);
  }
}
