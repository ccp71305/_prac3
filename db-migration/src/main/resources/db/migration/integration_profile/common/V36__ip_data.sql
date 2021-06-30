-- Outbound Status Events

INSERT INTO `Format` (`id`,`code`,`format`,`directionCode`,`envelopeCode`,`contextCode`,`description`,`inttraVersion`,`envelopeVersion`,`grouped`,`active`,`createdDate`,`createdBy`,`lastModifiedDate`,`lastModifiedBy`,`archiveFormatType`)
VALUES (144, 'O_TT_IFTSTA_FF_V_1_0','IFTSTA','outbound','FF','publishContainerEvent','IFTSTA_FF_OUT','1','',0,1,CURRENT_TIMESTAMP(),'Admin',CURRENT_TIMESTAMP(),'Admin','315_IFTSTA');
