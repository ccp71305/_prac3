USE Network;
DELIMITER //

DROP PROCEDURE IF EXISTS `sp_NetworkParticipant_INSERT_byPK`//

CREATE PROCEDURE sp_NetworkParticipant_INSERT_byPK
  (
    IN p_Id                       VARCHAR(36),
    IN p_type                     VARCHAR(35),
    IN p_globalId                 VARCHAR(35),
    IN p_name                     VARCHAR(70),
    IN p_name1                    VARCHAR(35),
    IN p_name2                    VARCHAR(35),
    IN p_status                   VARCHAR(35),
    IN p_statusDate               DATETIME,
    IN p_statusBy                 VARCHAR(35),
    IN p_createdDate              DATETIME,
    IN p_createdBy                VARCHAR(35),
    IN p_lastModifiedDate         DATETIME,
    IN p_lastModifiedBy           VARCHAR(35),
    IN p_address_Id               VARCHAR(36),
    IN p_address_type             VARCHAR(35),
    IN p_address_street1          VARCHAR(35),
    IN p_address_street2          VARCHAR(35),
    IN p_address_street3          VARCHAR(35),
    IN p_address_street4          VARCHAR(35),
    IN p_address_city             VARCHAR(35),
    IN p_address_subdivision      VARCHAR(35),
    IN p_address_country          VARCHAR(35),
    IN p_address_latitude         VARCHAR(35),
    IN p_address_longitude        VARCHAR(35),
    IN p_address_geoLocationId    VARCHAR(35),
    IN p_address_url              VARCHAR(256),
    IN p_address_createdDate      DATETIME,
    IN p_address_createdBy        VARCHAR(35),
    IN p_address_lastModifiedDate DATETIME,
    IN p_address_lastModifiedBy   VARCHAR(35)
  )

  BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
      ROLLBACK;
      SELECT 'An error has occurred, operation rollbacked and the stored procedure was terminated';
      -- TODO: Need to strenghten error and warning handling
    END;
    START TRANSACTION;
    INSERT INTO NetworkParticipant
    (Id,
     type,
     globalId,
     name,
     name1,
     name2,
     status,
     statusDate,
     statusBy,
     createdDate,
     createdBy,
     lastModifiedDate,
     lastModifiedBy)
    VALUES
      (p_Id,
        p_type,
        p_globalId,
        p_name,
        p_name1,
        p_name2,
        p_status,
        p_statusDate,
        p_statusBy,
        p_createdDate,
        p_createdBy,
       p_lastModifiedDate,
       p_lastModifiedBy);

    INSERT INTO Address
    (Id,
     NetworkParticipantId,
     type,
     street1,
     street2,
     street3,
     street4,
     city,
     subdivision,
     country,
     latitude,
     longitude,
     geoLocationId,
     url,
     createdDate,
     createdBy,
     lastModifiedDate,
     lastModifiedBy)
    VALUES
      (p_address_Id,
        p_Id,
        p_address_type,
        p_address_street1,
        p_address_street2,
        p_address_street3,
        p_address_street4,
        p_address_city,
        p_address_subdivision,
        p_address_country,
        p_address_latitude,
       p_address_longitude,
       p_address_geoLocationId,
       p_address_url,
       p_address_createdDate,
       p_address_createdBy,
       p_address_lastModifiedDate,
       p_address_lastModifiedBy);
    COMMIT;

  END//

DROP PROCEDURE IF EXISTS `sp_NetworkParticipant_DELETE_byPK`//

CREATE PROCEDURE sp_NetworkParticipant_DELETE_byPK
  (
    IN p_Id VARCHAR(36)
  )

  BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
      ROLLBACK;
      SELECT 'An error has occurred, operation rollbacked and the stored procedure was terminated';
    END;
    START TRANSACTION;

    DELETE FROM Address WHERE NetworkParticipantId = p_id;
    DELETE FROM NetworkParticipant WHERE id = p_id;

    COMMIT;

  END//

DROP PROCEDURE IF EXISTS `sp_NetworkParticipant_UPDATE`//

CREATE PROCEDURE sp_NetworkParticipant_UPDATE
  (
    IN p_Id                       VARCHAR(36),
    IN p_type                     VARCHAR(35),
    IN p_globalId                 VARCHAR(35),
    IN p_name                     VARCHAR(70),
    IN p_name1                    VARCHAR(35),
    IN p_name2                    VARCHAR(35),
    IN p_status                   VARCHAR(35),
    IN p_statusDate               DATETIME,
    IN p_statusBy                 VARCHAR(35),
    IN p_createdDate              DATETIME,
    IN p_createdBy                VARCHAR(35),
    IN p_lastModifiedDate         DATETIME,
    IN p_lastModifiedBy           VARCHAR(35),
    IN p_address_Id               VARCHAR(36),
    IN p_address_type             VARCHAR(35),
    IN p_address_street1          VARCHAR(35),
    IN p_address_street2          VARCHAR(35),
    IN p_address_street3          VARCHAR(35),
    IN p_address_street4          VARCHAR(35),
    IN p_address_city             VARCHAR(35),
    IN p_address_subdivision      VARCHAR(35),
    IN p_address_country          VARCHAR(35),
    IN p_address_latitude         VARCHAR(35),
    IN p_address_longitude        VARCHAR(35),
    IN p_address_geoLocationId    VARCHAR(35),
    IN p_address_url              VARCHAR(256),
    IN p_address_createdDate      DATETIME,
    IN p_address_createdBy        VARCHAR(35),
    IN p_address_lastModifiedDate DATETIME,
    IN p_address_lastModifiedBy   VARCHAR(35)
  )

  BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
      ROLLBACK;
      SELECT 'An error has occurred, operation rollbacked and the stored procedure was terminated';
      -- TODO: Need to strenghten error and warning handling
    END;
    START TRANSACTION;
    UPDATE NetworkParticipant
    SET
      type = p_type,
      globalId = p_globalId,
      name = p_name,
      name1 = p_name1,
      name2 = p_name2,
      status = p_status,
      statusDate = p_statusDate,
      statusBy = p_statusBy,
      createdDate = p_createdDate,
      createdBy = p_createdBy,
      lastModifiedDate = p_lastModifiedDate,
      lastModifiedBy = p_lastModifiedBy
    WHERE
      Id = p_Id;

    UPDATE Address
    SET
      type = p_address_type,
      street1 = p_address_street1,
      street2 = p_address_street2,
      street3 = p_address_street3,
      street4 = p_address_street4,
      city = p_address_city,
      subdivision = p_address_subdivision,
      country = p_address_country,
      latitude = p_address_latitude,
      longitude = p_address_longitude,
      geoLocationId = p_address_geoLocationId,
      url = p_address_url,
      createdDate = p_address_createdDate,
      createdBy = p_address_createdBy,
      lastModifiedDate = p_address_lastModifiedDate,
      lastModifiedBy = p_address_lastModifiedBy
    WHERE
      Id = p_address_Id
      AND NetworkParticipantId = p_Id;

    COMMIT;

  END//

COMMIT;