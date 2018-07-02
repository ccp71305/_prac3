ALTER TABLE `Role` ADD COLUMN category VARCHAR(35) NULL default null after description;

UPDATE Network.`Role` SET description='Network Connection Edit Role', category='CUSTOMER' WHERE `role`='CONNECTION_EDIT';
UPDATE Network.`Role` SET description='Network Admin Role', category='INTTRA' WHERE `role`='NETWORK_ADMIN';
UPDATE Network.`Role` SET description='Network User Role', category='CUSTOMER' WHERE `role`='NETWORK_USER';
UPDATE Network.`Role` SET description='On Behalf Admin Role', category='INTTRA' WHERE `role`='OBO_ADMIN';
UPDATE Network.`Role` SET description='Sudo Admin Role', category='INTTRA' WHERE `role`='SUDO_ADMIN';

UPDATE Network.`Role` SET description='Admin role for Company Administrators' WHERE `role`='COMPANY_USER_ADMIN';

UPDATE Network.`Role` SET description='OS User Role', category='CUSTOMER' WHERE `role`='OCEANSCHEDULE_API_USER';
UPDATE Network.`Role` SET description='OS User Role', category='CUSTOMER' WHERE `role`='OCEANSCHEDULE_USER';

UPDATE Network.`Role` SET description='CFAST Allocation Edit Role', category='CUSTOMER' WHERE `role`='ALLOCATION_EDIT';
UPDATE Network.`Role` SET description='CFAST Allocation Super Role', category='CUSTOMER' WHERE `role`='ALLOCATION_SUPER';
UPDATE Network.`Role` SET description='CFAST Allocation View Role', category='CUSTOMER' WHERE `role`='ALLOCATION_VIEW';
UPDATE Network.`Role` SET description='CFAST Booking Notice Add Role', category='CUSTOMER' WHERE `role`='BOOKING_NOTICE_ADD';
UPDATE Network.`Role` SET description='CFAST CAM User Role', category='CUSTOMER' WHERE `role`='CAM_USER';
UPDATE Network.`Role` SET description='CFAST Contract Edit Role', category='CUSTOMER' WHERE `role`='CONTRACT_EDIT';
UPDATE Network.`Role` SET description='CFAST Customer Edit Role', category='CUSTOMER' WHERE `role`='CUSTOMER_EDIT';
UPDATE Network.`Role` SET description='CFAST Forecast Edit Role', category='CUSTOMER' WHERE `role`='FORECAST_EDIT';
UPDATE Network.`Role` SET description='CFAST Forecast Super Role', category='CUSTOMER' WHERE `role`='FORECAST_SUPER';
UPDATE Network.`Role` SET description='CFAST Forecast View Role', category='CUSTOMER' WHERE `role`='FORECAST_VIEW';
UPDATE Network.`Role` SET description='CFAST Supply Edit Role', category='CUSTOMER' WHERE `role`='SUPPLY_EDIT';
UPDATE Network.`Role` SET description='CFAST Supply View Role', category='CUSTOMER' WHERE `role`='SUPPLY_VIEW';

UPDATE Network.`Role` SET description='Booking Admin Role', category='CUSTOMER' WHERE `role`='BOOKING_ADMIN';
UPDATE Network.`Role` SET description='Booking Carrier Confirm-Pending-Decline', category='CARRIER' WHERE `role`='BOOKING_CPD';
UPDATE Network.`Role` SET description='Booking Shipper Request-Amend-Cancel', category='CUSTOMER' WHERE `role`='BOOKING_RAC';
