package com.inttra.mercury.config;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TrimConfigCommentsTransformTest {
    private final String config = "" +
            "database:\n" +
            "  # the name of the JDBC driver, mysql in our case\n" +
            "  driverClass: com.mysql.jdbc.Driver\n" +
            "  # plain text user. Use `${awsps:/key}` placeholder to use Parameter Store (set up EC2 -> Parameter Store)\n" +
            "  user:  admin\n" +
            "  # # plain text password. Use `${awsps:/key}` placeholder to use Parameter Store (set up EC2 -> Parameter Store)\n" +
            "  password: #$%^#$";

    @Test
    public void shouldClearComments() {
        //when
        String clearConfig = new TrimConfigCommentsTransform().apply(config);

        //then
        assertThat(clearConfig).contains("#"); // in password
        assertThat(clearConfig).isEqualTo("" +
                "database:\n" +
                "  driverClass: com.mysql.jdbc.Driver\n" +
                "  user:  admin\n" +
                "  password: #$%^#$");
    }
}
