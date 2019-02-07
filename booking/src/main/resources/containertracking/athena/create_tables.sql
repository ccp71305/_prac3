CREATE DATABASE IF NOT EXISTS %2$s
LOCATION 's3://%1$s/%2$s';

drop table if exists %2$s.IFTSTA_IN_HEADER;

CREATE EXTERNAL TABLE %2$s.IFTSTA_IN_HEADER (
`TX_SET_HDR_NUMBER` bigint,
`SENDER_ID` string,
`SENDER_QUALIFIER` string,
`RECEIVER_ID` string,
`RECEIVER_QUALIFIER` string,
`MESSAGE_ID` string,
`MESSAGE_NUMBER` string,
`MESSAGE_FUNCTION_CODE` string,
`PROCESSED_FLAG` string,
`INTFC_PROCESSING_STATUS` string,
`INTFC_PROCESSING_DATETIME` DATE,
`COMMENTS` string,
`RECEIVED_DATETIME` DATE,
`MESSAGE_DATETIME` DATE,
`CARRIER` string,
`CARRIER_CODE_AGE` string,
`CARRIER_REF` string,
`BOOKING_MATCH_METHOD_ID` bigint,
`BOOKING_SERVICE_ID` int,
`BK_MATCH_IND` int,
`BK2_MATCH_IND` int,
`SI_MATCH_IND` int,
`BL_MATCH_IND` int,
`FOUR_F_MATCH_IND` int,
`LAST_PROCESS_ID` int
) PARTITIONED BY (
  zip string 
)
ROW FORMAT SERDE 'org.apache.hadoop.hive.serde2.lazy.LazySimpleSerDe'
WITH SERDEPROPERTIES (
  'serialization.format' = '^',
  'field.delim' = '^',
  'collection.delim' = 'undefined',
  'mapkey.delim' = 'undefined'
) LOCATION 's3://%1$s/%2$s/IFTSTA_IN_HEADER/'
TBLPROPERTIES ('has_encrypted_data'='true');

msck repair table %2$s.IFTSTA_IN_HEADER;

drop table if exists %2$s.IFTSTA_IN_STATUS_REF;

CREATE EXTERNAL TABLE %2$s.IFTSTA_IN_STATUS_REF (
  `tx_set_hdr_number` bigint,
  `consign_item_number` int,
  `consign_status_item_number` int,
  `status_ref_item_number` int,
  `reference_qualifier` string,
  `reference_number` string 
) PARTITIONED BY (
  zip string 
)
ROW FORMAT SERDE 'org.apache.hadoop.hive.serde2.lazy.LazySimpleSerDe'
WITH SERDEPROPERTIES (
  'serialization.format' = '^',
  'field.delim' = '^',
  'collection.delim' = 'undefined',
  'mapkey.delim' = 'undefined'
) LOCATION 's3://%1$s/%2$s/IFTSTA_IN_STATUS_REF/'
TBLPROPERTIES ('has_encrypted_data'='true');

msck repair table %2$s.IFTSTA_IN_STATUS_REF;

drop table if exists %2$s.IFTSTA_IN_CONSIGN_STATUS;

CREATE EXTERNAL TABLE %2$s.IFTSTA_IN_CONSIGN_STATUS (
  `tx_set_hdr_number` bigint,
  `consign_item_number` int,
  `status_code` string,
  `consign_status_item_number` int,
  `status` int,
  `status_reason` string 
) PARTITIONED BY (
  zip string 
)
ROW FORMAT SERDE 'org.apache.hadoop.hive.serde2.lazy.LazySimpleSerDe'
WITH SERDEPROPERTIES (
  'serialization.format' = '^',
  'field.delim' = '^',
  'collection.delim' = 'undefined',
  'mapkey.delim' = 'undefined'
) LOCATION 's3://%1$s/%2$s/IFTSTA_IN_CONSIGN_STATUS/'
TBLPROPERTIES ('has_encrypted_data'='true');

msck repair table %2$s.IFTSTA_IN_CONSIGN_STATUS;

drop table if exists %2$s.iftsta_in_status_date;

CREATE EXTERNAL TABLE %2$s.iftsta_in_status_date (
  `tx_set_hdr_number` bigint,
  `consign_item_number` int,
  `consign_status_item_number` int,
  `status_date_item_number` int,
  `date_qualifier` string,
  `date_and_time` string,
  `date_format` string 
) PARTITIONED BY (
  zip string 
)
ROW FORMAT SERDE 'org.apache.hadoop.hive.serde2.lazy.LazySimpleSerDe'
WITH SERDEPROPERTIES (
  'serialization.format' = '^',
  'field.delim' = '^',
  'collection.delim' = 'undefined',
  'mapkey.delim' = 'undefined'
) LOCATION 's3://%1$s/%2$s/IFTSTA_IN_STATUS_DATE/'
TBLPROPERTIES ('has_encrypted_data'='true');

msck repair table %2$s.IFTSTA_IN_STATUS_DATE;

drop table if exists %2$s.IFTSTA_IN_STATUS_LOC;

CREATE EXTERNAL TABLE %2$s.IFTSTA_IN_STATUS_LOC (
  `tx_set_hdr_number` bigint,
  `consign_item_number` int,
  `consign_status_item_number` int,
  `status_loc_item_number` int,
  `location_qualifier` string,
  `location_id` string,
  `location_code_qualifier` string,
  `location_res_agen` string,
  `location_place` string,
  `location_id1` string,
  `location_code_qualifier1` string,
  `location_id2` string,
  `location_code_qualifier2` string 
) PARTITIONED BY (
  zip string 
)
ROW FORMAT SERDE 'org.apache.hadoop.hive.serde2.lazy.LazySimpleSerDe'
WITH SERDEPROPERTIES (
  'serialization.format' = '^',
  'field.delim' = '^',
  'collection.delim' = 'undefined',
  'mapkey.delim' = 'undefined'
) LOCATION 's3://%1$s/%2$s/IFTSTA_IN_STATUS_LOC/'
TBLPROPERTIES ('has_encrypted_data'='true');

msck repair table %2$s.IFTSTA_IN_STATUS_LOC;

drop table if exists %2$s.IFTSTA_IN_STATUS_EQUIP;

CREATE EXTERNAL TABLE %2$s.IFTSTA_IN_STATUS_EQUIP (
  `tx_set_hdr_number` bigint,
  `consign_item_number` int,
  `consign_status_item_number` int,
  `status_equip_item_number` int,
  `equipment_qualifier` string,
  `equipment_id` string,
  `equipment_type_id` string,
  `equipment_supplier_code` string,
  `equipment_fe_indicator` string 
) PARTITIONED BY (
  zip string 
)
ROW FORMAT SERDE 'org.apache.hadoop.hive.serde2.lazy.LazySimpleSerDe'
WITH SERDEPROPERTIES (
  'serialization.format' = '^',
  'field.delim' = '^',
  'collection.delim' = 'undefined',
  'mapkey.delim' = 'undefined'
) LOCATION 's3://%1$s/%2$s/IFTSTA_IN_STATUS_EQUIP/'
TBLPROPERTIES ('has_encrypted_data'='true');

msck repair table %2$s.IFTSTA_IN_STATUS_EQUIP;

drop table if exists %2$s.iftsta_in_status_trans;

CREATE EXTERNAL TABLE %2$s.iftsta_in_status_trans (
  `tx_set_hdr_number` bigint,
  `consign_item_number` int,
  `consign_status_item_number` int,
  `status_trans_item_number` int,
  `transport_qualifier` string,
  `conveyance_reference_number` string,
  `transport_mode` string,
  `carrier_id` int,
  `carrier_name` string,
  `transport_id` string,
  `transport_id_code` string,
  `means_of_transport` string,
  `transport_nation` string 
) PARTITIONED BY (
  zip string 
)
ROW FORMAT SERDE 'org.apache.hadoop.hive.serde2.lazy.LazySimpleSerDe'
WITH SERDEPROPERTIES (
  'serialization.format' = '^',
  'field.delim' = '^',
  'collection.delim' = 'undefined',
  'mapkey.delim' = 'undefined'
) LOCATION 's3://%1$s/%2$s/IFTSTA_IN_STATUS_TRANS/'
TBLPROPERTIES ('has_encrypted_data'='true');

msck repair table %2$s.IFTSTA_IN_STATUS_TRANS;