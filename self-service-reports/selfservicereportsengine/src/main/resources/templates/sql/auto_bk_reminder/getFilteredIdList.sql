SELECT
    inttra_reference
from
    edw.edw_booking_report
where
    last_status IN ('Requested', 'Amended', 'Pending')
AND
    carrier_id=$CARRIER_ID
AND
    booker_country_un_code in ($COUNTRY_CODE_STRING_LIST)
AND
    last_revision_date BETWEEN '$START_DATE' AND SYSDATE
AND
    first_revision_date BETWEEN '$FROM_CREATION_DATE' AND '$TO_CREATION_DATE'
ORDER BY inttra_reference;