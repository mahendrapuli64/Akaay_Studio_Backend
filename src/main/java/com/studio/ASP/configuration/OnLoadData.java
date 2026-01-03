package com.studio.ASP.configuration;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

@Component
public class OnLoadData implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {

    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {

        ConfigurableEnvironment env = event.getEnvironment();

        try {
            // Read DB connection values from application.properties
            String url  = env.getProperty("spring.datasource.url");
            String user = env.getProperty("spring.datasource.username");
            String pass = env.getProperty("spring.datasource.password");

            if (url == null || user == null) {
                System.out.println("⚠ DB details missing. Skipping DB property loading.");
                return;
            }

            System.out.println("🔄 Connecting to database BEFORE Spring Boot initializes…");

            // Connect manually
            Connection con = DriverManager.getConnection(url, user, pass);

            String sql = "SELECT prop_key, prop_value FROM app_properties";
            Map<String, Object> map = new HashMap<>();

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {
                    String k = rs.getString("prop_key");
                    String v = rs.getString("prop_value");
                    map.put(k, v);
                    System.out.println("Loaded: " + k + " = " + v);
                }
            }

            con.close();

            // Add to the Environment at highest priority
            env.getPropertySources().addFirst(
                    new MapPropertySource("db-properties", map)
            );

            System.out.println("✔ Successfully loaded DB properties BEFORE Spring starts");

        } catch (Exception ex) {
            System.out.println("⚠ ERROR loading DB properties early: " + ex.getMessage());
        }
    }
}
