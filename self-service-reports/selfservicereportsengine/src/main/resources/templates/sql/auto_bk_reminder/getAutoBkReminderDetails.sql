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
    plor_country_name,
    main_pol_city,
    main_pol_country,
    main_pod_country,
    plod_country_name,
    main_pod_vessel || ' / ' ||main_pod_voyage as vessel_voyage,
    (CASE service_type
         WHEN 'FCL/FCL' THEN 'FCL (Full Container Load)'
         WHEN 'FCL' THEN 'FCL (Full Container Load)'
         WHEN 'FCL/LCL' THEN 'LCL (Less than Container Load)'
         WHEN 'LCL' THEN 'LCL (Less than Container Load)'
         ELSE null
    end) as service_type
FROM
    edw.v_edw_abr_report
WHERE
    inttra_reference IN ($INTTRA_REFERENCE_LIST);
