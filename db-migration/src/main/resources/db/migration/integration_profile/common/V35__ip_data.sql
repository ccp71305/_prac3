-- Outbound Status Events

INSERT INTO `Format` (`id`,`code`,`format`,`directionCode`,`envelopeCode`,`contextCode`,`description`,`inttraVersion`,`envelopeVersion`,`grouped`,`active`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`,`archiveFormatType`)
VALUES (143, 'O_TT_IFTSTA_D99B_V_2_0','IFTSTA','outbound','EDIFACT','publishContainerEvent','IFTSTA_D99B_OUT','1','D99B',0,1,CURRENT_TIMESTAMP(),'Admin',CURRENT_TIMESTAMP(),'Admin','315_IFTSTA');
