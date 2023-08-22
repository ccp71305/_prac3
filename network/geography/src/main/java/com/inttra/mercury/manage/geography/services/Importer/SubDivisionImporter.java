package com.inttra.mercury.manage.geography.services.Importer;

import com.google.inject.Inject;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;

public class SubDivisionImporter {

    private final String SUBDIVISION_SERVICE_NAME = "/reference/subdivision";
    private final String CREATE_SUBDIVISION_SERVICE_PATH = "";
    private final String UPDATE_SUBDIVISION_SERVICE_PATH = "/{id}";
    private final String DELETE_SUBDIVISION_SERVICE_PATH = "/{id}";

    private final ServiceClient serviceClient;
    private final ServiceDefinition serviceDefinition;


    @Inject
    SubDivisionImporter(ServiceDefinition serviceDefinition, ServiceClient serviceClient) {
        this.serviceDefinition = serviceDefinition;
        this.serviceClient = serviceClient;
    }

    /**
     * To import geography file details.
     *
     * @param detail
     * @return boolean
     * */
    public boolean importGeographyStagingDetail(GeographyStagingDetail detail) {
        /*
         * write switch case for GeographyActionType ADD, UPDATE, DELETE
         * call relevant method
         * */

        return false;
    }


    /**
     * To create subdivision
     *
     * @param subdivision
     * @return
     * */
    private void createSubDivision(Subdivision subdivision) {
        /*
         * call service api to create subdivision
         * */
    }

    /**
     * To update subdivision
     *
     * @param subdivision
     * @return
     * */
    private void UpdateSubDivision(Subdivision subdivision) {
        /*
         * call service api to update subdivision
         * */
    }


    /**
     * To delete subdivision
     *
     * @param subdivision
     * @return
     * */
    private void deleteSubDivision(Subdivision subdivision) {
        /*
         * call service api to delete subdivision
         * */

        /*
        * Note: if any country have dependent data than need to decide.
        *   --> Location
         */
    }
}
