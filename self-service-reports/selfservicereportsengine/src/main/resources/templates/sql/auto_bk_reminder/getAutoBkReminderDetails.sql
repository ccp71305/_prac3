SELECT
    last_status,
    carrier_name,
    total_container_count,
    last_revision_date,
    booker_name ,
    booker_id,
    booker_country_name,
    inttra_reference,
    carrier_booking_number,
    shippers_reference,
    channel,
    service_type,
    plor_country_name,
    main_pol_city,
    main_pol_country,
    main_pod_country,
    plod_country_name,
        main_pod_vessel || ' / ' ||main_pod_voyage as vessel_voyage
from
    edw.edw_booking_report
where
    inttra_reference IN ($INTTRA_REFERENCE_LIST);
