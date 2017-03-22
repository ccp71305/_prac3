USE Network;
DELIMITER //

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

COMMIT;