INSERT INTO `subscriptions` (`subscriptionId`, `participantId`, `contextCode`) VALUES
	(10, 1, 'publishContainerEvent'),
	(20, 1, 'publishContainerEvent'),
	(30, 1, 'publishContainerEvent');

INSERT INTO `subscription_actions` (`actionId`, `subscriptionId`, `targetType`, `targetId`) VALUES
	(1, 10, 'IntegrationProfileFormat', '52'),
	(2, 10, 'IntegrationProfileFormat', '53'),
	(3, 20, 'IntegrationProfileFormat', '52');
