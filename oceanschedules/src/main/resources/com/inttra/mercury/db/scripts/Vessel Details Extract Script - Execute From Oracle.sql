-- Create a list of vessel details for all LLOYDS Codes within CARRIER_SCHEDULE
with v as (
select lloyds_number, max(vessel_name) as vessel_name
from inttra.carrier_schedule
group by lloyds_number
)
select
'insert into Network.ScheduleVesselDetails values (' ||
'''' ||  replace(substr(nvl(nvl(vsl.NAME,v.vessel_name), DBMS_RANDOM.string('x',10)) ,1,50),'''','~') || ''',' || --as vesselName
'''' ||   replace(substr(to_char(v.LLOYDS_NUMBER),1,7),'''','~') || ''',' || --as imo
'''' ||   replace(substr( nvl(OPERATOR, DBMS_RANDOM.string('x',10)),1,50),'''','~') || ''',' || --as operator
'''' ||   replace(DBMS_RANDOM.string('x',10),'''','~') || ''',' || --as callSign
'''' ||   replace(substr( NVL(vsl.flag, DBMS_RANDOM.string('x',5)),1,50),'''','~') || ''',' || --as flagName
'''' ||   trim(to_char(nvl(vsl.YEAR_BUILD, DBMS_RANDOM.Value(1950,2017)),'9999')) || ''',' || --as yearBuilt
'NULL,' || --as groupBeneficialOwner
trim(to_char( NVL(CAPACITY,DBMS_Random.Value(1000,3000)),'9999')) || ',' || -- as teuCount
trim(to_char( NVL(GROSS_TONNAGE,DBMS_Random.Value(20000,50000)),'999999' )) || ',' || --as grossTonnage
trim(to_char( NVL(LENGTH,DBMS_Random.Value(125,325)),'999999,999')) || ',' || --as length
trim(to_char( NVL(BEAM,DBMS_Random.Value(125,325)),'999999,999')) || ',' || --as breadth
'''' ||   replace(SUBSTR(NVL(OWNER,DBMS_Random.string('x',10)),1,50),'''','~') || ''',' || --as registeredOwner
'''Active'',' || -- as vesselStatus
'''20170613'', ' || -- as vesselStatusDate
'NULL, ' || -- as previousVesselName
'''Ocean Vessel'', ' || -- as vesselTypeGroup
'''' ||   replace(NVL(REGISTRY_PORT,DBMS_Random.string('x',10)),'''','~') || ''',' || -- as registryPort
trim(to_char( NVL(DRAFT,DBMS_Random.Value(10,100)),'999999,999')) ||  -- as draught
');'
from v
left outer join INTTRA.INTTRA_VESSEL vsl
on v.lloyds_number = vsl.lloyds_number
;
