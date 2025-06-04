UPDATE Network.LEGACY_USERS lu
SET FORCE_MIGRATION=1, LAST_MODIFIED_BY= "MIGRATION_ADMIN"
WHERE lu.USER_ID not in (select lu.USER_ID  from LEGACY_USERS lu WHERE lu.LOGIN_NAME
    in ("CU2000","CU2100","CA2000","CU1000","fred.moerkerken","CRICUSREF","CU2000osng","carriertest","osqaga1","osqaga2","osqaga3","osqaga4"))
and lu.MIGRATED = 0
and lu.USER_ACCOUNT_STATUS ='ACT'
and lu.FORCE_MIGRATION = 0 ;
