DROP SCHEMA IF EXISTS edw_audit;
CREATE SCHEMA edw_audit;
SET SCHEMA edw_audit;

CREATE TABLE elt_batch_audit
(
  batch_id                    INTEGER     NOT NULL,
  batch_name                  VARCHAR(30) NOT NULL,
  stg_load_end_datetime       TIMESTAMP,
  ext_stg_load_start_datetime TIMESTAMP,
  ext_stg_load_end_datetime   TIMESTAMP,
  udl_load_start_datetime     TIMESTAMP,
  udl_load_end_datetime       TIMESTAMP,
  rs_load_start_datetime      TIMESTAMP,
  rs_load_end_datetime        TIMESTAMP,
  batch_load_status           VARCHAR(50) NOT NULL
);

CREATE TABLE elt_process_audit
(
  process_id            INTEGER,
  batch_id              INTEGER,
  process_name          VARCHAR(100),
  status                VARCHAR(20),
  start_datetime        TIMESTAMP,
  end_datetime          TIMESTAMP,
  primary_source_name   VARCHAR(100),
  target_name           VARCHAR(100),
  inserted_record_count BIGINT,
  updated_record_count  BIGINT,
  deleted_record_count  BIGINT,
  error_text            VARCHAR(4000),
  load_type             VARCHAR(100)
);
