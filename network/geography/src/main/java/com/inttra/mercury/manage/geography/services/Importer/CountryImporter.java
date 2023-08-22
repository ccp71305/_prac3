package com.inttra.mercury.manage.geography.services.Importer;

import com.google.inject.Inject;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;

public class CountryImporter {

    private final String COUNTRY_SERVICE_NAME = "/reference/country";
    private final String CREATE_COUNTRY_SERVICE_PATH = "";
    private final String UPDATE_COUNTRY_SERVICE_PATH = "/{id}";
    private final String DELETE_COUNTRY_SERVICE_PATH = "/{id}";

    private final ServiceClient serviceClient;
    private final ServiceDefinition serviceDefinition;


    @Inject
    CountryImporter(ServiceDefinition serviceDefinition, ServiceClient serviceClient) {
        this.serviceDefinition = serviceDefinition;
        this.serviceClient = serviceClient;
    }

    /**
     * To import geography file details.
     *
     * @param geographyStagingDetail
     * @return boolean
     * */
    public boolean importGeographyStagingDetail(GeographyStagingDetail detail) {
        /*
        * write switch case for GeographyActionType ADD, UPDATE, DELETE
        * call relevant method
        * */
        /*
        switch (detail.getGeographyActionType()) {
            case ADD:
                // call create country api
                // if everything good return true;
                break;

            case UPDATE:
                // call update country api
                break;

            case DELETE:
                // call delete country api
                break;
        }*/

        return false;
    }


    /**
     * To create country
     *
     * @param country
     * @return
     * */
    private void createCountry(Country country) {
        /*
        * call service api to create country
        * */
        /*
        Response response = serviceClient.post(serviceDefinition.getUri() + CREATE_COUNTRY_SERVICE_PATH, country, Response.class);
        if(response.getStatus() != Response.Status.NO_CONTENT.getStatusCode()) {
            throw new RuntimeException("Error while creating company");
        }
        */
    }

    /**
     * To update country
     *
     * @param country
     * @return
     * */
    private void UpdateCountry(Country country) {
        /*
         * call service api to update country
         * */
    }


    /**
     * To delete country
     *
     * @param country
     * @return
     * */
    private void deleteCountry(Country country) {
        /*
         * call service api to delete country
         * */

        /*
        * Note: if any country have dependent data than need to decide.
        *   --> SubDivision Location
        *   --> CurrencyCode --> not null
				ConnectionRule_Country --> not null
				CountryRegionMapping --> not null
				EmbargoedCountry --> null
				CustomLocation --> null
				LocationAlias --> reftype --> null
				Address -> not having any id but country name. --> GeolocationId (legacy id)
        * */
    }
}
