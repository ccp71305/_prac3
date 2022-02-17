WITH bcr AS
         (
             SELECT distinct bc.*, bv3.CARRIER_REFERENCE_NUMBER FROM IWH_CLOUD.NI_BOOKING_CURRENT bc
             INNER JOIN IWH_CLOUD.NI_BOOKING_VERSION bv3 ON bc.LAST_VERSION_ID  = bv3.VERSION_ID WHERE bc.LAST_VERSION_ID IN
                                                                                                                                                                ($VERSION_ID_LIST)
         ), b_plor AS
         (
             SELECT bcr.LAST_VERSION_ID VERSION_ID,
                    (bl.CITY_NAME || ' (' || bl.UNLOCCODE || ')') location,
                    bl.EARLIEST_DEPARTURE_DATE,
                    row_number() over (partition by bcr.BOOKING_ID order by bl.VERSION_ID DESC) as row_numDesc
             FROM IWH_CLOUD.NI_BOOKING_LOCATIONS bl INNER JOIN IWH_CLOUD.NI_BOOKING_VERSION bv2 ON bl.VERSION_ID = bv2.VERSION_ID
                                                 INNER JOIN bcr ON bcr.BOOKING_ID = bv2.BOOKING_ID
             WHERE bl.LOCATION_TYPE = 'PlaceOfReceipt'
               AND bv2.STATUS IN ('Requested', 'Amended')
         ), b_plod AS
         (
             SELECT bcr.LAST_VERSION_ID VERSION_ID,
                    (bl.CITY_NAME || ' (' || bl.UNLOCCODE || ')') location,
                    bl.LATEST_DELIVERY_DATE,
                    row_number() over (partition by bcr.BOOKING_ID order by bl.VERSION_ID DESC) as row_numDesc
             FROM IWH_CLOUD.NI_BOOKING_LOCATIONS bl INNER JOIN IWH_CLOUD.NI_BOOKING_VERSION bv2 ON bl.VERSION_ID = bv2.VERSION_ID
                                                 INNER JOIN bcr ON bcr.BOOKING_ID = bv2.BOOKING_ID
             WHERE bl.LOCATION_TYPE = 'PlaceOfDelivery'
               AND bv2.STATUS IN ('Requested', 'Amended')
         ), c_container AS
         (
             SELECT bcr.LAST_VERSION_ID VERSION_ID,
                    c.CONTAINER_PROFILE_CODE,
                    c.CONTAINER_TYPE,
                    c.CONTAINER_NUMBER,
                    ce.TRANSPORT_NAME LATEST_EVENT_VESSEL,
                    ce.CONVEYANCE_NUMBER LATEST_EVENT_VOYAGE,
                    ce.EVENT_TYPE,
                    ce.EVENT_DATE,
                    (ce.EVENT_GEOGRAPHY.CITY_NAME || ' (' || ce.EVENT_GEOGRAPHY.CITY_UN_CODE || ')') EVENT_LOCATION,
                    row_number() over (partition by c.container_number order by ce.container_event_id desc) as row_num
             FROM bcr
                      INNER JOIN iwh.container_event_reference cer on bcr.carrier_reference_number = UPPER(cer.value)
                      inner join iwh.container_event ce on cer.container_event_id = ce.container_event_id
                      inner join iwh.container c on ce.container_number = c.container_number
             WHERE cer.reference_type = 'Carrier Booking Number'
               AND bcr.carrier_reference_number is not null
         ),b_confirmation_dates AS
         (
             SELECT bcr.BOOKING_ID ,
                    bv3.VERSION_DATE,
                    row_number() over (partition by bcr.BOOKING_ID order by bv3.VERSION_ID ASC) as row_numASC,
                     row_number() over (partition by bcr.BOOKING_ID order by bv3.VERSION_ID DESC) as row_numDESC
             FROM bcr INNER JOIN IWH_CLOUD.NI_BOOKING_VERSION bv3 ON bcr.BOOKING_ID = bv3.BOOKING_ID
             WHERE bv3.STATUS = 'Confirmed'
         ), b_parties AS
         (
             SELECT bcr.BOOKING_ID,
                    bcr.LAST_VERSION_ID VERSION_ID,
                    (bp.PARTY_TYPE || '$' || bp.INTTRA_COMPANY_ID || '$' || bp.NAME) PARTY FROM IWH_CLOUD.NI_BOOKING_PARTIES bp
                    INNER JOIN bcr ON bp.BOOKING_ID = bcr.BOOKING_ID
         )
    SELECT
    bcr.BOOKING_ID ,
    bcr.LAST_VERSION_ID ,
    bcr.LAST_STATUS,
    bv.CARRIER_ID ,
    bv.CARRIER_NAME ,
    bv.CARRIER_REFERENCE_NUMBER ,
    bd.REFERENCES REFERENCES_ARRAY,
    bv.MOVE_TYPE,
    b_plor.location PLOR_LOCATION,
    b_plor.EARLIEST_DEPARTURE_DATE,
    bd.TRANSPORT_LEGS,
    bv.POL_ESTIMATED_DEPARTURE_DATE,
    bv.POD_ESTIMATED_ARRIVAL_DATE,
    b_plod.location PLOD_LOCATION,
    b_plod.LATEST_DELIVERY_DATE,
    bv.TOTAL_CONTAINER_COUNT,
    bd.PACKAGES ,
    (CASE bv.REEFER_FLAG WHEN 1 THEN 'Y' ELSE 'N' END) REEFER_FLAG,
    (CASE bv.HAZMAT_FLAG WHEN 1 THEN 'Y' ELSE 'N' END) HAZMAT_FLAG,
    bv.SHIPMENT_ID,
    bv.INTTRA_REFERENCE_NUMBER,
    'INTTRA' BOOKING_TYPE,
    c.CONTAINER_PROFILE_CODE,
    c.CONTAINER_TYPE,
    c.CONTAINER_NUMBER,
    c.LATEST_EVENT_VESSEL,
    c.LATEST_EVENT_VOYAGE,
    c.EVENT_TYPE LAST_REPORTED_EVENT,
    c.EVENT_DATE LAST_REPORTED_EVENT_DATE,
    c.EVENT_LOCATION LAST_REPORTED_EVENT_LOCATION,
    bcr.FIRST_VERSION_DATE,
    (SELECT VERSION_DATE FROM b_confirmation_dates WHERE BOOKING_ID = bcr.BOOKING_ID AND row_numASC = 1) FIRST_CONFIRMATION_DATE,
    (SELECT VERSION_DATE FROM b_confirmation_dates WHERE BOOKING_ID = bcr.BOOKING_ID AND row_numDESC = 1) LAST_CONFIRMATION_DATE,
    bv.VERSION_DATE,
    bv.BOOKER_NAME,
    bv.BOOKER_ID,
    bd.COMMENTS,
    (SELECT RTRIM(XMLAGG(xmlelement(e,bp.PARTY,'|').extract('//text()') order by bp.VERSION_ID DESC).getclobval(),'|') FROM b_parties bp WHERE bp.BOOKING_ID = bcr.BOOKING_ID) PARTIES
    FROM bcr INNER JOIN IWH_CLOUD.NI_BOOKING_VERSION bv ON bcr.LAST_VERSION_ID = bv.VERSION_ID
    LEFT OUTER JOIN b_plor ON b_plor.VERSION_ID = bv.VERSION_ID AND b_plor.row_numDesc = 1
    LEFT OUTER JOIN IWH_CLOUD.NI_BOOKING_DETAILS bd ON bd.VERSION_ID = bv.VERSION_ID
    LEFT OUTER JOIN b_plod ON b_plod.VERSION_ID = bv.VERSION_ID AND b_plod.row_numDesc = 1
    LEFT OUTER JOIN c_container c ON c.VERSION_ID = bv.VERSION_ID AND c.row_num = 1