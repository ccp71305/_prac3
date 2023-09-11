/* ION-2827*/

INSERT INTO Network.StatusEventCode (eventCode, description, classifier, active, createdDateUtc, createdBy, lastModifiedDateUtc, lastModifiedBy)
VALUES("VB", "Vessel Berth at POD", "ACT", 1, CURRENT_TIMESTAMP, "Admin", CURRENT_TIMESTAMP, "Admin"); 

INSERT INTO Network.StatusEventCode (eventCode, description, classifier, active, createdDateUtc, createdBy, lastModifiedDateUtc, lastModifiedBy)
VALUES("VE", "Estimated Vessel Berth at POD", "EST", 1, CURRENT_TIMESTAMP, "Admin", CURRENT_TIMESTAMP, "Admin"); 
