package com.inttra.mercury.db.migration;

import java.io.IOException;
import java.net.URL;
import java.util.Properties;

public class ConnectionSettingsReader {

    private static final String DB_URL_OPT = "db.url";
    private static final String DB_USER_OPT = "db.user";
    private static final String DB_PASSWORD_OPT = "db.password";
    private static final String USE_AWS_PARAMSTORE = "use.aws.paramstore";

    public ConnectionSettings getForEnv(String env) {
        Properties properties = new Properties();
        try {

            URL propertiesResource = getPropertyFileUrl(env);

            properties.load(propertiesResource.openStream());

            String url = properties.getProperty(DB_URL_OPT);
            String user = properties.getProperty(DB_USER_OPT);
            String password = properties.getProperty(DB_PASSWORD_OPT);
            boolean useAwsParamStore = Boolean.parseBoolean(properties.getProperty(USE_AWS_PARAMSTORE));

            return new ConnectionSettings(url, user, password, useAwsParamStore);

        } catch (IOException e) {
            throw new IllegalArgumentException("Unable to find db connection settings for: " + env);
        }
    }

    private URL getPropertyFileUrl(String env) {
        URL propertiesResource = getClass().getClassLoader().getResource(String.format("%s.connection.properties", env));
        if (propertiesResource == null) {
            throw new IllegalArgumentException("Unable to find db connection settings for: " + env);
        }
        return propertiesResource;
    }


}
