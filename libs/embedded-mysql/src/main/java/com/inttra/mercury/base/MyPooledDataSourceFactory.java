package com.inttra.mercury.base;

import lombok.Builder;
import lombok.Data;
import org.apache.ibatis.datasource.pooled.PooledDataSourceFactory;

import java.util.Properties;

@Builder
@Data
public class MyPooledDataSourceFactory extends PooledDataSourceFactory {

    private String url;

    private String userName;

    private String password;

    public MyPooledDataSourceFactory(String url, String userName, String password) {
        this.url = url;
        this.userName = userName;
        this.password = password;
        this.setProperties(getProperties());
    }

    private Properties getProperties() {
        Properties properties = new Properties();
        properties.setProperty("driver", "com.mysql.jdbc.Driver");
        properties.setProperty("url", url);
        properties.setProperty("username", userName);
        properties.setProperty("password", password);
        return properties;
    }
}
