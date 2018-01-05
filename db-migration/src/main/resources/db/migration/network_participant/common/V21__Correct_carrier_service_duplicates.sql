-- Corrections resulting from CAM-1416

update CarrierServicePort set serviceId = 1908 where serviceId = 1911 and countryId = 1910 and locationId = 238212;

delete from CarrierServicePort where serviceId = 1911;
delete from CarrierService where id = 1911;

delete from CarrierServicePort where serviceId = 1901;
delete from CarrierService where id = 1901;

delete from CarrierServicePort where serviceId = 1914;
delete from CarrierService where id = 1914;


