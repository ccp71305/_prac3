INSERT INTO `subscriptions` (`subscriptionId`,`participantId`,`contextCode`) VALUES (1,3,'publishContainerEvent');
INSERT INTO `subscriptions` (`subscriptionId`,`participantId`,`contextCode`) VALUES (2,4,'publishContainerEvent');

INSERT INTO `subscription_actions` (`actionId`,`subscriptionId`,`targetType`,`targetId`) VALUES (1,1,'integrationProfileFormat','3');
INSERT INTO `subscription_actions` (`actionId`,`subscriptionId`,`targetType`,`targetId`) VALUES (2,2,'integrationProfileFormat','4');
