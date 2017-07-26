package com.inttra.mercury.subscriptions.persistence;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;

public interface TestDataMapper {
    String INSERT_SUBSCRIPTIONS = "INSERT INTO `subscriptions` (`subscriptionId`, `participantId`, `contextCode`) VALUES" +
            "(10, 1, 'acceptBookingRequest')," +
            "(20, 2, 'confirmBooking')," +
            "(30, 1, 'externalBKSuccess');";
    String INSERT_ACTIONS = "INSERT INTO `subscription_actions` (`actionId`, `subscriptionId`, `targetType`, `targetId`) VALUES" +
            "(1, 10, 'IntegrationProfileFormat', '1')," +
            "(2, 10, 'IntegrationProfileFormat', '1')," +
            "(3, 20, 'IntegrationProfileFormat', '2');";

    @Insert(INSERT_SUBSCRIPTIONS)
    void insertSubscriptions();

    @Insert(INSERT_ACTIONS)
    void insertActions();

    @Delete("DELETE FROM `subscriptions`")
    void cleanupSubscriptions();

    @Delete("DELETE FROM `subscription_actions`")
    void cleanupActions();
}
