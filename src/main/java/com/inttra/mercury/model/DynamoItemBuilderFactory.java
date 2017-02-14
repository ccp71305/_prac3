package com.inttra.mercury.model;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;

/**
 * Created by rnd001 on 2/13/2017.
 */
public class DynamoItemBuilderFactory {

    @Inject
    @Named("NetworkParticipantItemBuilder")
    private NetworkParticipantItemBuilder networkParticipantItemBuilder;

    public IDynamoItemBuilder getDynamoItemBuilder (Object object) {
        IDynamoItemBuilder iDynamoItemBuilder = null;
        if (object.getClass().getName().equals("com.inttra.mercury.model.networkparticipant.NetworkParticipant")) {
            iDynamoItemBuilder = networkParticipantItemBuilder;
        }
        return iDynamoItemBuilder;
    }

}
