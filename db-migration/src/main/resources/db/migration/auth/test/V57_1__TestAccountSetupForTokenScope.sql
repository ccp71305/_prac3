INSERT INTO Network.LEGACY_USERS
(USER_ID, NEW_USER_ID, PW_STATUS_CODE, LOGIN_NAME, USER_ACCOUNT_STATUS, PASSWORD, EXPIRATION_DATE, CREATION_DATE, DATE_SET, LAST_ACCESS, LOGIN_FAILURE, FIRST_FAILURE, DELETED_DATE, LAST_LEGAL_AGREEMENT_ID, FIRST_NAME, SURNAME, MIDDLE_NAME, EMAIL_ADDRESS, PRIMARY_PHONE, MOBILE_PHONE, ALTERNATE_PHONE, FAX, `POSITION`, DEPARTMENT, PREFERRED_LANGUAGE, COMPANY_ID, ADMIN)
VALUES(1234567, (select userId from User where login = 'devtest@inttra.com'), null, '1000_devtest@inttra.com', 'ACT', null, null, null, null, null, 0, null, null, 0, '', '', '', '', '', '', '', '', '', '', '', 1000, 1);

INSERT INTO Network.Legacy_UserRole
(userId, inttraCompanyId, role_id, createdBy, createdDate, lastModifiedBy, lastModifiedDate)
VALUES(1234567, '1000', 3004, '', CURRENT_TIMESTAMP, '', CURRENT_TIMESTAMP);

INSERT INTO Network.Legacy_UserRole
(userId, inttraCompanyId, role_id, createdBy, createdDate, lastModifiedBy, lastModifiedDate)
VALUES(1234567, '1000', 3020, '', CURRENT_TIMESTAMP, '', CURRENT_TIMESTAMP);

INSERT INTO Network.Legacy_UserRole
(userId, inttraCompanyId, role_id, createdBy, createdDate, lastModifiedBy, lastModifiedDate)
VALUES(123123, '1000', 3004, '', CURRENT_TIMESTAMP, '', CURRENT_TIMESTAMP);

INSERT INTO Network.Legacy_UserRole
(userId, inttraCompanyId, role_id, createdBy, createdDate, lastModifiedBy, lastModifiedDate)
VALUES(123123, '1000', 3020, '', CURRENT_TIMESTAMP, '', CURRENT_TIMESTAMP);
