USE Network;
DELIMITER //

DROP PROCEDURE IF EXISTS `insert_update_subdivision`//

CREATE PROCEDURE insert_update_subdivision
  (
    IN p_Id               VARCHAR(36),
    IN p_standardName     VARCHAR(70),
    IN p_latitude         VARCHAR(35),
    IN p_longitude        VARCHAR(35),
    IN p_countryReference VARCHAR(36),
    IN p_statusCode       VARCHAR(35),
    IN p_statusDate       DATETIME,
    IN p_statusBy         VARCHAR(35),
    IN p_createdDate      DATETIME,
    IN p_createdBy        VARCHAR(35),
    IN p_lastModifiedDate DATETIME,
    IN p_lastModifiedBy   VARCHAR(35),
    IN p_Identifiers      VARCHAR(2000),
    IN p_Aka              VARCHAR(2000)
  )
  BEGIN
    DECLARE strLen INT DEFAULT 0;
    DECLARE SubStrLen INT DEFAULT 0;
    DECLARE params VARCHAR(2000);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
      ROLLBACK;
      GET DIAGNOSTICS CONDITION 1 @sqlstate = RETURNED_SQLSTATE, @errno = MYSQL_ERRNO, @text = MESSAGE_TEXT;
      SET @full_error = CONCAT("ERROR ", @errno, " (", @sqlstate, "): ", @text);
      SELECT @full_error;
    END;

    START TRANSACTION;

    INSERT INTO Subdivision (
      Id,
      standardName,
      latitude,
      longitude,
      countryReferenceId,
      statusCode,
      statusDate,
      statusBy,
      createdDate,
      createdBy,
      lastModifiedDate,
      lastModifiedBy)
    VALUES (
      p_Id,
      p_standardName,
      p_latitude,
      p_longitude,
      p_countryReference,
      p_statusCode,
      p_statusDate,
      p_statusBy,
      p_createdDate,
      p_createdBy,
      p_lastModifiedDate,
      p_lastModifiedBy)
    ON DUPLICATE KEY UPDATE
      standardName       = p_standardName,
      latitude           = p_latitude,
      longitude          = p_longitude,
      countryReferenceId = p_countryReference,
      statusCode         = p_statusCode,
      statusDate         = p_statusDate,
      statusBy           = p_statusBy,
      createdDate        = p_createdDate,
      createdBy          = p_createdBy,
      lastModifiedDate   = p_lastModifiedDate,
      lastModifiedBy     = p_lastModifiedBy;

    do_identifiers:
    LOOP
      IF p_Identifiers = '' OR p_Identifiers IS NULL
      THEN
        LEAVE do_identifiers;
      END IF;

      SET strLen = CHAR_LENGTH(p_Identifiers);
      SET params = SUBSTRING_INDEX(p_Identifiers, ',', 9);

      INSERT INTO SubdivisionIdentifier
      (subdivisionReferenceId, Id, type, value, effectiveFrom, effectiveUntil,
       createdDate, createdBy, lastModifiedDate, lastModifiedBy)
      VALUES (p_Id,
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 1), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 2), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 3), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 4), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 5), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 6), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 7), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 8), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 9), ',', -1))
      ON DUPLICATE KEY UPDATE
        subdivisionReferenceId = p_Id,
        Id                     = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 1), ',', -1),
        type                   = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 2), ',', -1),
        value                  = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 3), ',', -1),
        effectiveFrom          = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 4), ',', -1),
        effectiveUntil         = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 5), ',', -1),
        createdDate            = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 6), ',', -1),
        createdBy              = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 7), ',', -1),
        lastModifiedDate       = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 8), ',', -1),
        lastModifiedBy         = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 9), ',', -1);

      SET SubStrLen = CHAR_LENGTH(SUBSTRING_INDEX(p_Identifiers, ',', 9)) + 2;
      SET p_Identifiers = MID(p_Identifiers, SubStrLen, strLen); -- cut the 1st list item out

    END LOOP do_identifiers;

    do_aka:
    LOOP
      IF p_Aka = '' OR p_Aka IS NULL
      THEN
        LEAVE do_aka;
      END IF;

      SET strLen = CHAR_LENGTH(p_Aka);
      SET params = SUBSTRING_INDEX(p_Aka, ',', 7);

      INSERT INTO SubdivisionAKA
      (subdivisionReferenceId, Id, alternativeName, active,
       createdDate, createdBy, lastModifiedDate, lastModifiedBy)
      VALUES (p_Id,
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 1), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 2), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 3), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 4), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 5), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 6), ',', -1),
              SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 7), ',', -1))
      ON DUPLICATE KEY UPDATE
        subdivisionReferenceId = p_Id,
        Id                     = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 1), ',', -1),
        alternativeName        = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 2), ',', -1),
        active                 = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 3), ',', -1),
        createdDate            = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 4), ',', -1),
        createdBy              = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 5), ',', -1),
        lastModifiedDate       = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 6), ',', -1),
        lastModifiedBy         = SUBSTRING_INDEX(SUBSTRING_INDEX(params, ',', 7), ',', -1);

      SET SubStrLen = CHAR_LENGTH(SUBSTRING_INDEX(p_Aka, ',', 7)) + 2;
      SET p_Aka = MID(p_Aka, SubStrLen, strLen); -- cut the 1st list item out

    END LOOP do_aka;

    COMMIT;
  END //
DELIMITER ;