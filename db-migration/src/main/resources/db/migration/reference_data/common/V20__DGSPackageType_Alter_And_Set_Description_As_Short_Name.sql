update Network.DGSPackageType
set shortName=substr(description, 1, 35)
where description is not null;