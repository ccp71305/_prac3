USE Network;
DELIMITER //

DROP PROCEDURE IF EXISTS `sp_Country_DELETE_byPK`//

CREATE PROCEDURE sp_Country_DELETE_byPK
  (
    IN p_Id VARCHAR(36)
  )

  BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
      ROLLBACK;
      GET DIAGNOSTICS CONDITION 1 @sqlstate = RETURNED_SQLSTATE, @errno = MYSQL_ERRNO, @text = MESSAGE_TEXT;
      SET @full_error = CONCAT("ERROR ", @errno, " (", @sqlstate, "): ", @text);
      SELECT @full_error;
    END;

    START TRANSACTION;

    DELETE FROM CountryIdentifier WHERE countryReferenceId = p_id;
    DELETE FROM CountryAKA WHERE countryReferenceId = p_id;
    DELETE FROM Country WHERE Id = p_id;

    COMMIT;

  END//

COMMIT;