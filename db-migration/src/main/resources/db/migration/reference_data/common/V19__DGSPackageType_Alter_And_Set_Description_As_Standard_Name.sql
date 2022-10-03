ALTER TABLE DGSPackageType MODIFY COLUMN standardName varchar (256);
UPDATE DGSPackageType dp
set dp.standardName=dp.description
where dp.Id is not null;
ALTER TABLE DGSPackageType MODIFY COLUMN standardName varchar (256) not null;