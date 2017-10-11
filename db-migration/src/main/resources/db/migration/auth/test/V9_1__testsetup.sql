INSERT INTO `Module` (`code`,`description`,`lastModifiedDate`,`lastModifiedBy`) VALUES ('BillOfLading','moduleCode','2017-04-20 16:07:44','Admin');
INSERT INTO `Module` (`code`,`description`,`lastModifiedDate`,`lastModifiedBy`) VALUES ('Booking','moduleCode','2017-04-20 16:07:44','Admin');
INSERT INTO `Module` (`code`,`description`,`lastModifiedDate`,`lastModifiedBy`) VALUES ('ContainerAllocationManagement','moduleCode','2017-08-18 00:00:00','Admin');
INSERT INTO `Module` (`code`,`description`,`lastModifiedDate`,`lastModifiedBy`) VALUES ('ContainerEvent','moduleCode','2017-04-20 16:07:44','Admin');
INSERT INTO `Module` (`code`,`description`,`lastModifiedDate`,`lastModifiedBy`) VALUES ('eInvoice','moduleCode','2017-04-20 16:07:44','Admin');
INSERT INTO `Module` (`code`,`description`,`lastModifiedDate`,`lastModifiedBy`) VALUES ('OceanSchedule','moduleCode','2017-04-20 16:07:44','Admin');
INSERT INTO `Module` (`code`,`description`,`lastModifiedDate`,`lastModifiedBy`) VALUES ('ShippingInstruction','moduleCode','2017-04-20 16:07:44','Admin');
INSERT INTO `Module` (`code`,`description`,`lastModifiedDate`,`lastModifiedBy`) VALUES ('Network','moduleCode','2017-04-20 16:07:44','Admin');

UPDATE Module set rootPath = 'oceanschedules' where code = 'OceanSchedule';
UPDATE Module set rootPath = 'cam' where code = 'ContainerAllocationManagement';
UPDATE Module set rootPath = 'network' where code = 'NetworkServices';