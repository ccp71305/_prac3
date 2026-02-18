INSERT INTO Network.ParticipantAddOnTypeAttributes (addOnTypeId, addOnTypeAttribute, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES ((SELECT id FROM Network.ParticipantAddOnType WHERE addOnType = 'IONVB'), 'StatusReason', 'Termination of Service', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.ParticipantAddOnTypeAttributes (addOnTypeId, addOnTypeAttribute, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES ((SELECT id FROM Network.ParticipantAddOnType WHERE addOnType = 'IONVB'), 'StatusReason', 'Contract Terms Not Accepted', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.ParticipantAddOnTypeAttributes (addOnTypeId, addOnTypeAttribute, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES ((SELECT id FROM Network.ParticipantAddOnType WHERE addOnType = 'IONVB'), 'StatusReason', 'Pricing Not Accepted', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');

INSERT INTO Network.ParticipantAddOnTypeAttributes (addOnTypeId, addOnTypeAttribute, value, createdDate, createdBy, lastModifiedDate, lastModifiedBy)
VALUES ((SELECT id FROM Network.ParticipantAddOnType WHERE addOnType = 'IONVB'), 'StatusReason', 'Customer Moving to Alternative Solution', CURRENT_TIMESTAMP, 'Admin', CURRENT_TIMESTAMP, 'Admin');