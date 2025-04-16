-- ION-11972 - adding global_company_name to the existing view
-- redshiftetl.v_inttra_users source

CREATE OR REPLACE VIEW `redshiftetl`.`v_inttra_users` AS
SELECT * FROM `Network`.`V_INTTRA_Users`;