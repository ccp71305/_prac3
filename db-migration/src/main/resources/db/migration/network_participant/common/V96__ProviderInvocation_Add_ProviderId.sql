

SET @stmt_var=IF((SELECT COUNT(1) FROM Information_Schema.COLUMNS WHERE
					TABLE_SCHEMA      = 'Network' AND
            		TABLE_NAME        = 'ProviderConfiguration' AND
		            COLUMN_NAME       = 'providerId') = 0,
        		   		'ALTER TABLE `Network`.`ProviderInvocation` ADD COLUMN `providerId` varchar(128) AFTER `providerType`',
        		   		'select 1');
PREPARE stmt from @stmt_var;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
COMMIT;
