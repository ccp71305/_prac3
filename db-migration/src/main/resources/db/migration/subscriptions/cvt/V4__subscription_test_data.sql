INSERT INTO `subscriptions` (`subscriptionId`,`participantId`,`contextCode`) VALUES (1,75,'publishContainerEvent');
INSERT INTO `subscriptions` (`subscriptionId`,`participantId`,`contextCode`) VALUES (2,77,'publishContainerEvent');

INSERT INTO `subscription_actions` (`actionId`,`subscriptionId`,`targetType`,`targetId`) VALUES (1,1,'IntegrationProfileFormat','3');
INSERT INTO `subscription_actions` (`actionId`,`subscriptionId`,`targetType`,`targetId`) VALUES (2,2,'IntegrationProfileFormat','4');