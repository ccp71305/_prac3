SELECT carrier_booking_reference,
       bill_of_lading,
       carrier_name,
       container_profile_code,
       equivalent_to_code as container_type,
       container_number,
       vessel_name,
       voyage_number,
       event_type_desc,
       event_date,
       (case nvl(event_city_name, '00')
            when '00' then NULL
            else event_city_name || ' (' || event_city_un_code || ')'  end) latest_event_location
FROM edw.v_edw_booking_container_event_detail where inttra_reference in ($INTTRA_REFERENCE_LIST)