CREATE OR REPLACE VIEW redshiftetl.commercialentity AS
SELECT * FROM Network.CommercialEntity;

CREATE OR REPLACE VIEW redshiftetl.commercialentitycontact AS
SELECT * FROM Network.CommercialEntityContact;

CREATE OR REPLACE VIEW redshiftetl.commercialentityaddress AS
SELECT * FROM Network.CommercialEntityAddress;

CREATE OR REPLACE VIEW redshiftetl.commercialentitycontract AS
SELECT * FROM Network.CommercialEntityContract;

CREATE OR REPLACE VIEW redshiftetl.commercialentitycontactmap AS
SELECT * FROM Network.CommercialEntityContactMap;

CREATE OR REPLACE VIEW redshiftetl.commercialentityaddressmap AS
SELECT * FROM Network.CommercialEntityAddressMap;

CREATE OR REPLACE VIEW redshiftetl.commercialentitynetworkparticipantmap AS
SELECT * FROM Network.CommercialEntityNetworkParticipantMap;

CREATE OR REPLACE VIEW redshiftetl.commercialentitycontractmap AS
SELECT * FROM Network.CommercialEntityContractMap;