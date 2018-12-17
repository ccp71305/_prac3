SET SCHEMA edw_audit;

-- Batch without process records
INSERT INTO elt_batch_audit (batch_id, batch_name, stg_load_end_datetime, ext_stg_load_start_datetime, ext_stg_load_end_datetime, udl_load_start_datetime, udl_load_end_datetime, rs_load_start_datetime, rs_load_end_datetime, batch_load_status)
VALUES (118346, 'BK_REFERENCE', '2017-10-28 03:37:31.144996', null, null, null, null, null, null, 'STAGING LOAD COMPLETED');

-- Batch with status 'S3_TO_REDSHIFT_COMPLETE' and non-relevant process record
INSERT INTO elt_batch_audit (batch_id, batch_name, stg_load_end_datetime, ext_stg_load_start_datetime, ext_stg_load_end_datetime, udl_load_start_datetime, udl_load_end_datetime, rs_load_start_datetime, rs_load_end_datetime, batch_load_status)
VALUES (118348, 'TT', '2017-10-27 06:13:58.804479', null, null, '2017-10-27 06:14:08.355279', '2017-10-27 06:18:14.654273', '2017-10-27 06:19:23.611972', '2017-10-27 06:19:46.448978', 'S3_TO_REDSHIFT_COMPLETE');
INSERT INTO elt_process_audit (process_id, batch_id, process_name, status, start_datetime, end_datetime, primary_source_name, target_name, inserted_record_count, updated_record_count, deleted_record_count, error_text, load_type)
VALUES (2117488, 118348, 'UDL_ALIAS_LOAD', 'COMPLETE', '2017-10-27 06:14:08.499612', '2017-10-27 06:14:09.023511', 'STG_ALIAS', 'UDL_ALIAS', 14, null, null, null, 'STAGING_TO_UDL');

-- Batch with status 'S3_TO_REDSHIFT_COMPLETE' and process record, which include 'UDL_BOOKING' type with 'S3_TO_REDSHIFT' target
INSERT INTO elt_batch_audit (batch_id, batch_name, stg_load_end_datetime, ext_stg_load_start_datetime, ext_stg_load_end_datetime, udl_load_start_datetime, udl_load_end_datetime, rs_load_start_datetime, rs_load_end_datetime, batch_load_status)
VALUES (118347, 'BK2', '2017-10-27 04:30:46.307102', null, null, '2017-10-27 04:30:50.058890', '2017-10-27 08:03:52.656744', '2017-10-27 08:04:26.422059', '2017-10-27 08:06:32.874972', 'S3_TO_REDSHIFT_COMPLETE');
INSERT INTO elt_process_audit (process_id, batch_id, process_name, status, start_datetime, end_datetime, primary_source_name, target_name, inserted_record_count, updated_record_count, deleted_record_count, error_text, load_type)
VALUES (2117482, 118347, 'UDL_BOOKING_BK2_LOAD', 'COMPLETE', '2017-10-27 08:03:57.720529', '2017-10-27 08:04:01.830662', 'UDL_BOOKING', 'b_118347_p_2117482_S3_UDL_BOOKING.txt', 43449, null, null, null, 'UDL_TO_S3');
INSERT INTO elt_process_audit (process_id, batch_id, process_name, status, start_datetime, end_datetime, primary_source_name, target_name, inserted_record_count, updated_record_count, deleted_record_count, error_text, load_type)
VALUES (2117482, 118347, 'UDL_BOOKING_BK2_LOAD', 'COMPLETE', '2017-10-27 08:04:42.533252', '2017-10-27 08:05:06.181046', 'b_118347_p_2117482_S3_UDL_BOOKING.txt.gz', 'UDL_BOOKING', 43449, null, null, null, 'S3_TO_REDSHIFT');