INSERT INTO Network.ProviderType
(providerType, description, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES('FreightPayment', 'Provider for the PayCargo', 1, CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

SET @PROD_Inttracompany_ID = 1021686;

INSERT INTO Network.ProviderConfiguration (networkParticipantId, providerType, attributeName, attributeType, attributeValue, multivalued, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'AT',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'AD',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'BE',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'MC',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'BG',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'SM',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'HR',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'CH',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'CY',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'GB',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'CZ',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'VA',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'DK',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'EE',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'FI',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'FR',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'DE',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'GR',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'HU',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'IS',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'IE',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'IT',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'LV',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'LI',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'LT',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'MT',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'NL',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'NO',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'PL',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'PT',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'RO',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'SK',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'SI',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'ES',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'US',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'CA',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'AU',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin'),
    ((SELECT Id FROM Network.NetworkParticipant WHERE inttraCompanyId = @PROD_Inttracompany_ID), 'FreightPayment', 'countryEnabledForFreightPayment', 'COUNTRY', 'AE',1,1,CURRENT_TIMESTAMP,'Admin', CURRENT_TIMESTAMP, 'Admin');
