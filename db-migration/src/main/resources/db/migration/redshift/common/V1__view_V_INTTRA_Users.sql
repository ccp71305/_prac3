-- ION-11972 - adding global_company_name to the existing view
-- added left join `GlobalCompany` `gc` on `gc`.`id` = `np`.`globalId` to get the global_name

CREATE OR REPLACE VIEW `V_INTTRA_Users` AS
select
    `u`.`userId` AS `userId`,
    `LU`.`USER_ID` AS `legacyUserId`,
    `u`.`login` AS `loginName`,
    `u`.`emailAddress` AS `emailAddress`,
    `np`.`Id` AS `networkParticipantId`,
    `np`.`inttraCompanyId` AS `companyId`,
    `np`.`name` AS `companyName`,
    `u`.`firstName` AS `firstName`,
    `u`.`middleName` AS `middleName`,
    `u`.`surName` AS `surName`,
    `u`.`secondaryEmailAddress` AS `secondaryEmailAddress`,
    group_concat(`ur`.`role` separator ',') AS `roles`,
    `u`.`primaryPhone` AS `primaryPhone`,
    `u`.`mobilePhone` AS `mobilePhone`,
    `u`.`fax` AS `fax`,
    `u`.`createdDate` AS `createdDateUtc`,
    `u`.`lastModifiedDate` AS `lastModifiedDateUtc`,
    `u`.`createdBy` AS `createdBy`,
    `u`.`lastModifiedBy` AS `lastModifiedBy`,
    `u`.`lastLegalAgreementId` AS `lastLegalAgreementId`,
    `u`.`lastLegalAgreementDate` AS `lastLegalAgreementDate`,
    `uos`.`ofacStatus` AS `userOfacStatus`,
    `u`.`userStatus` AS `userStatus`,
    `u`.`lastLogin` AS `lastLogin`,
    `u`.`loginFailure` AS `loginFailure`,
    `u`.`firstFailure` AS `firstFailure`,
    `u`.`userType` AS `userType`,
    `u`.`preferredLanguage` AS `preferredLanguage`,
    `u`.`idpProvider` AS `idpProvider`,
    `np`.`globalId` AS `globalId`,
    `gc`.`globalCompanyName` as `globalCompanyName`
from
    (((((`User` `u`
        join `UserRole` `ur` on
            ((`u`.`userId` = `ur`.`userId`)))
        join `UserCompany` `uc` on
            (((`u`.`userId` = `uc`.`userId`)
                and (`uc`.`preferred` = 1))))
        join `NetworkParticipant` `np` on
            (((`np`.`inttraCompanyId` = `uc`.`inttraCompanyId`)
                and (`np`.`status` = 'Active'))))
        left join `GlobalCompany` `gc` on `gc`.`id` = `np`.`globalId`
        left join `UserOfacStatus` `uos` on
        (((`uos`.`userId` = `u`.`userId`)
            and (`uos`.`lastModifiedDate` = (
                select
                    max(`UserOfacStatus`.`lastModifiedDate`)
                from
                    `UserOfacStatus`
                where
                    (`UserOfacStatus`.`userId` = `uos`.`userId`))))))
        left join `LEGACY_USERS` `LU` on
        (((`LU`.`NEW_USER_ID` = `u`.`userId`)
            and (`LU`.`COMPANY_ID` = `np`.`inttraCompanyId`))))
group by
    `u`.`userId`
union all
select
    `LU`.`NEW_USER_ID` AS `userId`,
    `LU`.`USER_ID` AS `legacyUserId`,
    `LU`.`LOGIN_NAME` AS `loginName`,
    `LU`.`EMAIL_ADDRESS` AS `emailAddress`,
    `np`.`Id` AS `networkParticipantId`,
    `np`.`inttraCompanyId` AS `companyId`,
    `np`.`name` AS `companyName`,
    `LU`.`FIRST_NAME` AS `firstName`,
    `LU`.`MIDDLE_NAME` AS `middleName`,
    `LU`.`SURNAME` AS `surname`,
    NULL AS `secondaryEmailAddress`,
    group_concat(`lr`.`name` separator ',') AS `roles`,
    `LU`.`PRIMARY_PHONE` AS `primaryPhone`,
    `LU`.`MOBILE_PHONE` AS `mobilePhone`,
    `LU`.`FAX` AS `fax`,
    `LU`.`CREATION_DATE` AS `creationDate`,
    `LU`.`CREATION_DATE` AS `lastModifiedDateUtc`,
    `LU`.`LAST_MODIFIED_BY` AS `createdBy`,
    `LU`.`LAST_MODIFIED_BY` AS `lastModifiedBy`,
    `LU`.`LAST_LEGAL_AGREEMENT_ID` AS `lastLegalAgreementId`,
    `LU`.`LAST_LEGAL_AGREEMENT_DATE` AS `lastLegalAgreementDate`,
    `uos`.`ofacStatus` AS `userOfacStatus`,
    (case
         when (`LU`.`USER_ACCOUNT_STATUS` = 'ACT') then 'ACTIVE'
         when (`LU`.`USER_ACCOUNT_STATUS` = 'SUS') then 'SUSPENDED'
         when (`LU`.`USER_ACCOUNT_STATUS` = 'LKD') then 'LOCKED_OUT'
         when (`LU`.`USER_ACCOUNT_STATUS` = 'DEL') then 'DELETED'
         else NULL
        end) AS `userAccountStatus`,
    `LU`.`LAST_ACCESS` AS `lastLogin`,
    `LU`.`LOGIN_FAILURE` AS `loginFailure`,
    `LU`.`FIRST_FAILURE` AS `firstFailure`,
    'Legacy' AS `userType`,
    `LU`.`PREFERRED_LANGUAGE` AS `preferredLanguage`,
    'INTTRA' AS `idpProvider`,
    `np`.`globalId` AS `globalId`,
    `gc`.`globalCompanyName` as `globalCompanyName`
from
    ((((`LEGACY_USERS` `LU`
        join `Legacy_UserRole` `lur` on
            ((`LU`.`USER_ID` = `lur`.`userId`)))
        join `Legacy_Role` `lr` on
            ((`lur`.`role_id` = `lr`.`role_id`)))
        join `NetworkParticipant` `np` on
            (((`np`.`inttraCompanyId` = `LU`.`COMPANY_ID`)
                and (`np`.`status` = 'Active'))))
        left join `GlobalCompany` `gc` on `gc`.`id` = `np`.`globalId`
        left join `UserOfacStatus` `uos` on
        (((`uos`.`userId` = `LU`.`USER_ID`)
            and (`uos`.`lastModifiedDate` = (
                select
                    max(`UserOfacStatus`.`lastModifiedDate`)
                from
                    `UserOfacStatus`
                where
                    (`UserOfacStatus`.`userId` = `LU`.`USER_ID`))))))
where
    (`LU`.`MIGRATED` = 0)
group by
    `LU`.`USER_ID`;

CREATE OR REPLACE VIEW `redshiftetl`.`v_inttra_users` AS
SELECT * FROM `Network`.`V_INTTRA_Users`;