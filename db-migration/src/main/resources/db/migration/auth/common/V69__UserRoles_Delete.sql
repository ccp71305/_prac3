-- ION-9507
-- Removing the company_user_admin_role for INTTRA users.

DELETE FROM `UserRole` where inttraCompanyId = 1000 and `role` = 'COMPANY_USER_ADMIN';