WITH bcr AS
         (
             SELECT * FROM IWH.BOOKING_CURRENT bc WHERE bc.LAST_REVISION_ID IN
            ($REVISION_ID_LIST)
         ), b_parties AS
         (
             SELECT DISTINCT bcr.ORIGINAL_BOOKING_ID, BC2.COMPANY_TYPE , BC2.COMPANY_NAME , BC2.ES_COMPANY_ID ,
                             row_number() over (partition by BC2.COMPANY_TYPE order by BC2.PARTITION_DATE desc) as row_num
             FROM IWH.BOOKING_COMPANY BC2
                      INNER JOIN IWH.BOOKING B ON BC2.REVISION_ID = B.REVISION_ID
                      INNER JOIN bcr ON bcr.ORIGINAL_BOOKING_ID = b.ORIGINAL_BOOKING_ID
         ), b_transportation AS
         (
             SELECT bcr.ORIGINAL_BOOKING_ID, TRANSPORTATION_TYPE, ORIGIN_GEO, ORIGIN_ETD, DESTINATION_GEO, DESTINATION_ETA,
                    row_number() over (partition by bcr.ORIGINAL_BOOKING_ID order by TRANSPORTATION_ID ASC) as row_numASC
             FROM IWH.BOOKING_TRANSPORTATION bt INNER JOIN IWH.BOOKING B ON bt.REVISION_ID = B.REVISION_ID
                                                INNER JOIN bcr ON bcr.ORIGINAL_BOOKING_ID = b.ORIGINAL_BOOKING_ID
             WHERE bt.TRANSPORTATION_TYPE = 'Main Carriage'

         ), b_PLOR AS
         (
             SELECT bcr.ORIGINAL_BOOKING_ID,
                    bcr.LAST_STATUS,
                    CASE bcr.LAST_STATUS
                        WHEN 'Requested' THEN b.PLOR_GEO
                        WHEN 'Amended' THEN b.PLOR_GEO
                        WHEN 'Pending' THEN b_transportation.ORIGIN_GEO
                        WHEN 'Confirmed' THEN b_transportation.ORIGIN_GEO
                        ELSE (SELECT lb.PLOR_GEO FROM IWH.BOOKING lb WHERE lb.ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID AND lb.STATUS = 'Requested' AND ROWNUM =1)
                        END PLOR,
                    CASE bcr.LAST_STATUS
                        WHEN 'Requested' THEN b.PLOR_ETD
                        WHEN 'Amended' THEN b.PLOR_ETD
                        WHEN 'Pending' THEN b_transportation.ORIGIN_ETD
                        WHEN 'Confirmed' THEN b_transportation.ORIGIN_ETD
                        ELSE (SELECT lb.PLOR_ETD FROM IWH.BOOKING lb WHERE lb.ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID AND lb.STATUS = 'Requested' AND ROWNUM =1)
                        END PLOR_ETD
             FROM IWH.BOOKING B INNER JOIN bcr ON bcr.LAST_REVISION_ID = b.REVISION_ID
                                LEFT OUTER JOIN b_transportation ON bcr.ORIGINAL_BOOKING_ID = b_transportation.ORIGINAL_BOOKING_ID AND  b_transportation.row_numASC = 1
         ), b_confirmationDates AS
         (
             SELECT bcr.ORIGINAL_BOOKING_ID, b2.REVISION_DATE,
                    row_number() over (partition by bcr.ORIGINAL_BOOKING_ID order by b2.REVISION_ID ASC) as row_numASC,
                     row_number() over (partition by bcr.ORIGINAL_BOOKING_ID order by b2.REVISION_ID DESC) as row_numDESC
             FROM IWH.BOOKING b2 INNER JOIN bcr ON bcr.ORIGINAL_BOOKING_ID = b2.ORIGINAL_BOOKING_ID
             WHERE b2.STATUS = 'Confirmed'
         )
SELECT
    bcr.ORIGINAL_BOOKING_ID ,
    bcr.LAST_REVISION_ID,
    bcr.TOTAL_REVISIONS,
    bcr.LAST_STATUS,
    b.CARRIER_COMPANY_ID,
    b.CARRIER_COMPANY_NAME,
    b.CARRIER_REFERENCE,
    b.BL_REFERENCE_LIST,
    (CASE b.MOVE_TYPE
        WHEN '1' THEN 'DoorToDoor'
        WHEN '2' THEN 'DoorToPort'
        WHEN '3' THEN 'PortToDoor'
        WHEN '4' THEN 'PortToPort'
    ELSE b.MOVE_TYPE END) MOVE_TYPE,
    (CASE b_PLOR.PLOR.city_name
        WHEN NOT NULL THEN (b_PLOR.PLOR.city_name || ' (' || b_PLOR.PLOR.city_un_code || ')')
        ELSE NULL END) PLOR_Location,
    b_PLOR.PLOR_ETD,
    (CASE b.MAIN_POL_GEO.city_name
        WHEN NOT NULL THEN (b.MAIN_POL_GEO.city_name || ' (' || b.MAIN_POL_GEO.city_un_code || ')')
        ELSE NULL END) POL_Location,
    b.MAIN_POL_ETD,
    (CASE b.MAIN_POD_GEO.city_name
        WHEN NOT NULL THEN (b.MAIN_POD_GEO.city_name || ' (' || b.MAIN_POD_GEO.city_un_code || ')')
        ELSE NULL END) POD_Location,
    b.MAIN_POD_ETA,
    (CASE b.PLOD_GEO.city_name
        WHEN NOT NULL THEN (b.PLOD_GEO.city_name || ' (' || b.PLOD_GEO.city_un_code || ')')
        ELSE NULL END) PLOD_Location,
    b.PLOD_ETA,
    bc.CONTAINER_PROFILE_CODE,
    bct.UI_DESCRIPTION ContainerType,
    bcl.CONTAINER_NUMBER ,
    ce.TRANSPORT_NAME LAST_EVENT_VESSEL,
    ce.CONVEYANCE_NUMBER LAST_EVENT_VOYAGE,
    bcl.LAST_CONTAINER_EVENT_TYPE LAST_REPORTED_EVENT,
    bcl.LAST_CONTAINER_EVENT_DATE LAST_REPORTED_EVENT_DATE,
    (CASE ce.EVENT_GEOGRAPHY.city_name
        WHEN NOT NULL THEN (ce.EVENT_GEOGRAPHY.city_name || ' (' || ce.EVENT_GEOGRAPHY.city_un_code || ')')
        ELSE NULL END) LAST_REPORTED_EVENT_LOCATION,
    bcr.FIRST_REVISION_DATE,
    (SELECT REVISION_DATE FROM b_confirmationDates WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID AND row_numASC = 1) FIRST_CONFIRMATION_DATE,
    (SELECT REVISION_DATE FROM b_confirmationDates WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID AND row_numDESC = 1) LAST_CONFIRMATION_DATE,
    b.REVISION_DATE ,
    bcr.BOOKING_NUMBER INTTRA_REF_NUMBER,
    b.FW_REFERENCE_LIST,
    b.PO_REFERENCE_LIST,
    b.CT_REFERENCE_LIST,
    (SELECT LISTAGG(VALUE, ',') WITHIN GROUP (ORDER BY REVISION_ID) FROM IWH.BOOKING_REFERENCE br2
    WHERE br2.REVISION_ID = b.REVISION_ID AND br2.REFERENCE_TYPE = 'Tariff Number') TARIFFNUMBER_LIST,
    b.CP_REFERENCE_LIST,
    b.CN_REFERENCE_LIST,
    b.BOOKER_COMPANY_NAME,
    b.BOOKER_COMPANY_ID,
    b.SHIPPER_COMPANY_NAME,
    b.SHIPPER_COMPANY_ID,
    b.CONSIGNEE_COMPANY_NAME,
    b.CONSIGNEE_COMPANY_ID,
    (SELECT ES_COMPANY_ID  FROM b_parties WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID
        AND COMPANY_TYPE = 'ContractParty' AND ES_COMPANY_ID IS NOT NULL
        AND ROW_NUM = 1) CONTRACT_COMPANY_ID,
    (SELECT COMPANY_NAME  FROM b_parties WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID
    AND COMPANY_TYPE = 'ContractParty' AND ES_COMPANY_ID IS NOT NULL
    AND ROW_NUM = 1) CONTRACT_COMPANY_NAME,
    b.NOTIFY_COMPANY_NAME MAIN_NOTIFY_PARTY_NAME,
    b.NOTIFY_COMPANY_ID MAIN_NOTIFY_PARTY_ID,
    b.NOTIFY2_COMPANY_NAME,
    b.NOTIFY2_COMPANY_ID,
    (SELECT ES_COMPANY_ID  FROM b_parties WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID
    AND COMPANY_TYPE = 'NotifyParty3' AND ES_COMPANY_ID IS NOT NULL
    AND ROW_NUM = 1) NOTIFY3_COMPANY_ID,
    (SELECT COMPANY_NAME  FROM b_parties WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID
    AND COMPANY_TYPE = 'NotifyParty3' AND ES_COMPANY_ID IS NOT NULL
    AND ROW_NUM = 1) NOTIFY3_COMPANY_NAME,
    b.FORWARDER_COMPANY_NAME,
    b.FORWARDER_COMPANY_ID,
    bcr.BOOKING_TYPE,
    bcr.TOTAL_CONTAINER_COUNT,
    (SELECT bli.cargo_description_init FROM iwh.booking_line_item bli
    WHERE bli.revision_id = bcr.LAST_REVISION_ID
    AND rownum = 1) cargo_description,
    (CASE b.REEFER_FLAG WHEN 1 THEN 'Y' ELSE 'N' END) REEFER_FLAG,
    (CASE b.HAZMAT_FLAG WHEN 1 THEN 'Y' ELSE 'N' END) HAZMAT_FLAG,
    b.SH_REFERENCE_LIST,
    bcr.SHIPMENT_ID,
    (CASE bcl.LAST_CONTAINER_EVENT_TYPE WHEN NULL THEN 'NO' ELSE 'YES' END) IN_TRANSIT
FROM
    IWH.BOOKING b INNER JOIN bcr ON bcr.LAST_REVISION_ID = b.REVISION_ID
    INNER JOIN IWH.BOOKING_CONTAINER bc ON bcr.LAST_REVISION_ID = bc.REVISION_ID
    INNER JOIN INTTRA.BK_CONTAINER_TYPE bct ON bc.CONTAINER_PROFILE_CODE = bct.CONTAINER_TYPE_CODE
    LEFT OUTER JOIN IWH.BOOKING_CONTAINER_LINK bcl ON bcr.ORIGINAL_BOOKING_ID = bcl.ORIGINAL_BOOKING_ID
    LEFT OUTER JOIN IWH.CONTAINER_EVENT ce ON bcl.LAST_CONTAINER_EVENT_ID = ce.CONTAINER_EVENT_ID
    LEFT OUTER JOIN b_PLOR ON b_PLOR.ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID
ORDER BY bcr.PARTITION_DATE DESC