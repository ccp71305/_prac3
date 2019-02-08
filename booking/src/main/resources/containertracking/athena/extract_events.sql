select
h.carrier || '_' || crn.reference_number as hashKey,
'ce_' || se.equipment_id || '_' || coalesce(sn.reference_number, '') || '_' || cast(se.tx_set_hdr_number as varchar) as sortKey,
se.equipment_id as equipmentId,
h.carrier as carrierScac,
crn.reference_number as carrierReferenceNumber,
se.tx_set_hdr_number as txSetHdrNumber,
cs.status_code as statusCode,
sd.date_and_time as dateValue,
sd.date_format as dateFormat,
sl.location_id as statusLocationCode,
se.equipment_type_id as equipmentTypeId,
sn.reference_number as sealNumber,
st.means_of_transport as vesselName,
st.conveyance_reference_number as conveyanceNumber,
se.equipment_fe_indicator as fullEmptyIndicator,
h.zip as zip
from
%1$s.iftsta_in_status_equip as se

join
%1$s.iftsta_in_header as h 
on
se.tx_set_hdr_number = h.tx_set_hdr_number

left outer join
%1$s.iftsta_in_status_ref as sn
on
se.tx_set_hdr_number = sn.tx_set_hdr_number and sn.reference_qualifier = 'SN'

join
%1$s.iftsta_in_status_ref as crn
on
se.tx_set_hdr_number = crn.tx_set_hdr_number and crn.reference_qualifier = 'BN' and crn.reference_number is not null

join
%1$s.iftsta_in_consign_status as cs
on
se.tx_set_hdr_number = cs.tx_set_hdr_number

join
%1$s.iftsta_in_status_date as sd
on
se.tx_set_hdr_number = sd.tx_set_hdr_number

join
%1$s.iftsta_in_status_loc as sl
on
se.tx_set_hdr_number = sl.tx_set_hdr_number

left outer join
%1$s.iftsta_in_status_trans as st
on
se.tx_set_hdr_number = st.tx_set_hdr_number

where h.zip like '%2$s'

group by 1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16
