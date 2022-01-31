with bcr as  
            ( 
               SELECT * FROM udl.v_udl_booking_current where last_source_version_id IN  
            ($REVISION_ID_LIST) 
            ), b_reference as  
            ( 
               Select bv.original_booking_id,  br.reference_type_desc, br.reference_number from udl.v_udl_booking_reference br inner join udl.v_udl_booking bv  
               on br.udl_booking_id = bv.udl_booking_id 
            ), b_transport as  
            ( 
               Select bv.original_booking_id, bt.stage_sequence, (bt.start_city_name || ' (' || bt.start_city_unlocode || ')') start_location,  
               bt.start_etd_date, (bt.end_city_name || ' (' || bt.end_city_unlocode || ')') end_location, bt.end_eta_date 
               from udl.v_udl_booking_transportation bt inner join udl.v_udl_booking bv  
               on bt.udl_booking_id = bv.udl_booking_id 
               where bt.transport_stage_type_desc = 'Main Carriage' 
            ), b_container_group as  
            ( 
               select bv.original_booking_id, bv.udl_booking_id, bcg.container_profile_code,  bcg.equivalent_to_code, bcg.container_number, bcg.container_count from udl.v_udl_booking_container_group bcg 
               inner join udl.v_udl_booking bv  
               on bcg.udl_booking_id = bv.udl_booking_id 
            ), b_parties as  
            ( 
               select bv.original_booking_id, bv.udl_booking_id, bp.company_id, bp.company_name, bp.company_type_desc from udl.v_udl_booking_party bp inner join udl.v_udl_booking bv  
               on bp.udl_booking_id = bv.udl_booking_id 
            ) 
            Select  
            bcr.original_booking_id, 
            bcr.last_source_version_id, 
            bcr.last_status, 
            bv.carrier_company_name, 
            bv.carrier_company_id, 
            bcr.carrier_reference, 
            bv.move_type_desc, 
            (bv.plor_city_name || ' (' || bv.plor_city_un_code || ')') plor_location, 
            bv.plor_etd, 
            (SELECT TOP 1 start_location from b_transport where original_booking_id = bcr.original_booking_id order by stage_sequence ) pol_location, 
            (SELECT TOP 1 start_etd_date from b_transport where original_booking_id = bcr.original_booking_id order by stage_sequence ) pol_etd, 
            (SELECT TOP 1 end_location from b_transport where original_booking_id = bcr.original_booking_id order by stage_sequence desc) pod_location, 
            (SELECT TOP 1 end_eta_date from b_transport where original_booking_id = bcr.original_booking_id order by stage_sequence desc) pod_etd, 
            (bv.plod_city_name || ' (' || bv.plod_city_un_code || ')') plod_location, 
            bv.plod_eta, 
            bcg.container_profile_code,  
            bcg.equivalent_to_code, 
            bcg.container_number, 
            (select sum(container_count) from b_container_group where udl_booking_id = bv.udl_booking_id) total_container_count, 
            (select LISTAGG(distinct bref.reference_type_desc || '$' || bref.reference_number, '|')  
            from b_reference bref where bref.original_booking_id = bcr.original_booking_id) bk_references, 
            (select LISTAGG(distinct bp.company_type_desc || '$' || bp.company_id || '$' || bp.company_name, '|')  
            from b_parties bp where bp.original_booking_id = bcr.original_booking_id) bk_parties, 
            (select top 1 bli.cargo_description from udl.v_udl_booking_line_item bli where bli.udl_booking_id = bv.udl_booking_id) cargo_description, 
            case bv.reefer_ind when 1 then 'Y' else 'N' end reefer_ind, 
            case bv.hazmat_ind when 1 then 'Y' else 'N' end hazmat_ind, 
            bv.customer_shipment_id, 
            bv.version_date, 
            bv.inttra_reference, 
            bv.booking_type, 
            bcr.first_revision_date, 
            (select top 1 bvc.version_date from udl.v_udl_booking bvc where bvc.udl_booking_id = bcr.first_confirmed_revision_id) first_confirmed_revision_date, 
            bcr.last_confirmed_date,  
            (select top 1 bc.comments from udl.v_udl_booking_comment bc where bc.udl_bk_comment_id = bv.udl_booking_id and bc.comment_type_desc = 'Carrier Comments') carrier_comments 
            from bcr 
            INNER JOIN udl.v_udl_booking bv on bcr.last_source_version_id = bv.source_version_id 
            left OUTER JOIN b_container_group bcg on bv.udl_booking_id = bcg.udl_booking_id