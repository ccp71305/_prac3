SELECT
    carrier_booking_reference,
    bill_of_lading,
    carrier_name,
    move_type_desc,
    (case nvl(plor_city_name, '00')
         when '00' then NULL
         else plor_city_name || ' (' || plor_city_un_code || ')'  end) plor_location,
    plor_etd,
    (case nvl(main_pol_city, '00')
         when '00' then NULL
         else main_pol_city || ' (' || main_pol_city_unlocode  || ')'  end) pol_location,
    main_pol_etd,
    (case nvl(main_pod_city, '00')
         when '00' then NULL
         else main_pod_city || ' (' || main_pod_city_unlocode || ')'  end) pod_location,
    main_pod_eta,
    (case nvl(plod_city_name, '00')
         when '00' then NULL
         else plod_city_name || ' (' || plod_city_un_code || ')'  end) plod_location,
    plod_eta,
    container_number,
    latest_event_vessel,
    latest_event_voyage,
    latest_event_typedesc,
    latest_event_date,
    (case nvl(latest_event_city_name, '00')
         when '00' then NULL
         else latest_event_city_name || ' (' || latest_event_cityunlocode || ')'  end) latest_event_location
FROM edw.v_edw_booking_report where inttra_reference in ($INTTRA_REFERENCE_LIST)