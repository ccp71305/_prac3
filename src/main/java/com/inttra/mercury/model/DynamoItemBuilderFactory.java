package com.inttra.mercury.model;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.model.country.CountryItemBuilder;
import com.inttra.mercury.model.location.LocationItemBuilder;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.subdivision.SubdivisionItemBuilder;

/**
 * Created by rnd001 on 2/13/2017.
 */
public class DynamoItemBuilderFactory {
//TODO: need to remove Guice @Named with @annotation + get rid of this factory if needed...
    @Inject
    @Named("NetworkParticipantItemBuilder")
    private NetworkParticipantItemBuilder networkParticipantItemBuilder;

    @Inject
    @Named("CountryItemBuilder")
    private CountryItemBuilder countryItemBuilder;

    @Inject
    @Named("SubdivisionItemBuilder")
    private SubdivisionItemBuilder subdivisionItemBuilder;

    @Inject
    @Named("LocationItemBuilder")
    private LocationItemBuilder locationItemBuilder;

    public IDynamoItemBuilder getDynamoItemBuilder (Object object) {
        IDynamoItemBuilder iDynamoItemBuilder = null;
        if (object.getClass().getName().equals("com.inttra.mercury.model.networkparticipant.NetworkParticipant")) {
            iDynamoItemBuilder = networkParticipantItemBuilder;
        } else if (object.getClass().getName().equals("com.inttra.mercury.model.country.Country")) {
            iDynamoItemBuilder = countryItemBuilder;
        } else if (object.getClass().getName().equals("com.inttra.mercury.model.subdivision.Subdivision")) {
            iDynamoItemBuilder = subdivisionItemBuilder;
        } else if (object.getClass().getName().equals("com.inttra.mercury.model.location.Location")) {
            iDynamoItemBuilder = locationItemBuilder;
        }
        return iDynamoItemBuilder;
    }

}
