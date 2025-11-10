-- ION-13323 - adding all missing network tables to redshift database

CREATE OR REPLACE VIEW `redshiftetl`.`applicationstatus` AS
SELECT * FROM `Network`.`ApplicationStatus`;

CREATE OR REPLACE VIEW `redshiftetl`.`carrier_eblprovider_connection` AS
SELECT * FROM `Network`.`Carrier_EBLProvider_Connection`;

CREATE OR REPLACE VIEW `redshiftetl`.`carrierconnection_request_status_reason` AS
SELECT * FROM `Network`.`CarrierConnection_Request_Status_Reason`;

CREATE OR REPLACE VIEW `redshiftetl`.`carrierconnection_request_servicemodule` AS
SELECT * FROM `Network`.`CarrierConnection_Request_ServiceModule`;

CREATE OR REPLACE VIEW `redshiftetl`.`carrierconnection_request_datafield` AS
SELECT * FROM `Network`.`CarrierConnection_Request_DataField`;

CREATE OR REPLACE VIEW `redshiftetl`.`carrierconnection_request` AS
SELECT * FROM `Network`.`CarrierConnection_Request`;

CREATE OR REPLACE VIEW `redshiftetl`.`carrierconnection_mapping_status_reason` AS
SELECT * FROM `Network`.`CarrierConnection_Mapping_Status_Reason`;

CREATE OR REPLACE VIEW `redshiftetl`.`carrierconnection_mapping_status` AS
SELECT * FROM `Network`.`CarrierConnection_Mapping_Status`;

CREATE OR REPLACE VIEW `redshiftetl`.`carrierconnection_loafile` AS
SELECT * FROM `Network`.`CarrierConnection_LOAFile`;

CREATE OR REPLACE VIEW `redshiftetl`.`companydomainwhitelist` AS
SELECT * FROM `Network`.`CompanyDomainWhitelist`;

CREATE OR REPLACE VIEW `redshiftetl`.`connectionrule` AS
SELECT * FROM `Network`.`ConnectionRule`;

CREATE OR REPLACE VIEW `redshiftetl`.`connectionrule_country` AS
SELECT * FROM `Network`.`ConnectionRule_Country`;

CREATE OR REPLACE VIEW `redshiftetl`.`connectionrule_datafield` AS
SELECT * FROM `Network`.`ConnectionRule_DataField`;

CREATE OR REPLACE VIEW `redshiftetl`.`countryregionmapping` AS
SELECT * FROM `Network`.`CountryRegionMapping`;

CREATE OR REPLACE VIEW `redshiftetl`.`currencycodes` AS
SELECT * FROM `Network`.`CurrencyCodes`;

CREATE OR REPLACE VIEW `redshiftetl`.`dgspackagetype` AS
SELECT * FROM `Network`.`DGSPackageType`;

CREATE OR REPLACE VIEW `redshiftetl`.`dangerousgoods` AS
SELECT * FROM `Network`.`DangerousGoods`;

CREATE OR REPLACE VIEW `redshiftetl`.`dangerousgoodsversion` AS
SELECT * FROM `Network`.`DangerousGoodsVersion`;

CREATE OR REPLACE VIEW `redshiftetl`.`eblprovider` AS
SELECT * FROM `Network`.`EBLProvider`;

CREATE OR REPLACE VIEW `redshiftetl`.`geographyfiledetails` AS
SELECT * FROM `Network`.`GeographyFileDetails`;

CREATE OR REPLACE VIEW `redshiftetl`.`geographystagingaudit` AS
SELECT * FROM `Network`.`GeographyStagingAudit`;

CREATE OR REPLACE VIEW `redshiftetl`.`geographystagingdetail` AS
SELECT * FROM `Network`.`GeographyStagingDetail`;

CREATE OR REPLACE VIEW `redshiftetl`.`geographystagingdetail_attributes` AS
SELECT * FROM `Network`.`GeographyStagingDetail_Attributes`;

CREATE OR REPLACE VIEW `redshiftetl`.`moduleattributes` AS
SELECT * FROM `Network`.`ModuleAttributes`;

CREATE OR REPLACE VIEW `redshiftetl`.`optionalvalidationdefinitions` AS
SELECT * FROM `Network`.`OptionalValidationDefinitions`;

CREATE OR REPLACE VIEW `redshiftetl`.`participantattributetypes` AS
SELECT * FROM `Network`.`ParticipantAttributeTypes`;

CREATE OR REPLACE VIEW `redshiftetl`.`participantattributes` AS
SELECT * FROM `Network`.`ParticipantAttributes`;

CREATE OR REPLACE VIEW `redshiftetl`.`providertype` AS
SELECT * FROM `Network`.`ProviderType`;

CREATE OR REPLACE VIEW `redshiftetl`.`region` AS
SELECT * FROM `Network`.`Region`;

CREATE OR REPLACE VIEW `redshiftetl`.`submodule` AS
SELECT * FROM `Network`.`SubModule`;

CREATE OR REPLACE VIEW `redshiftetl`.`submoduleentitlement` AS
SELECT * FROM `Network`.`SubModuleEntitlement`;

CREATE OR REPLACE VIEW `redshiftetl`.`subscriptioncontext` AS
SELECT * FROM `Network`.`SubscriptionContext`;

CREATE OR REPLACE VIEW `redshiftetl`.`subscription_customization_configuration` AS
SELECT * FROM `Network`.`Subscription_Customization_Configuration`;
