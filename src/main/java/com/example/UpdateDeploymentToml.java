package com.example;
import com.moandjiezana.toml.Toml;
import com.moandjiezana.toml.TomlWriter;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public class UpdateDeploymentToml {
    private static final Log log = LogFactory.getLog(UpdateDeploymentToml.class);
    public static void main(String[] args) throws Exception {


       // String basePath  = "/Users/uarulraj/Desktop/Git/UpdateDeploymenttoml/src/main";
        String propsFile = "resources/config.properties";
        String tomlFile  = "resources/deployment.toml";

        // Check files exist before proceeding
        File propsF = new File(propsFile);
        File tomlF  = new File(tomlFile);

        if (!propsF.exists()) {
            log.error("config.properties not found at: " + propsF.getAbsolutePath());
            return;
        }
        if (!tomlF.exists()) {
            log.error("deployment.toml not found at: " + tomlF.getAbsolutePath());
            return;
        }
        // --- Load .properties file ---
        // Load config.properties
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(propsF)) {
            props.load(fis);
        }
        log.info("Loaded config.properties: " + props);

        // Load deployment.toml
        Toml toml = new Toml().read(tomlF);
        Map<String, Object> deploymentMap = toml.toMap();
        log.info("BEFORE UPDATE: " + deploymentMap);

        // Update values from properties
        if (props.containsKey("db_url")) {
            getOrCreateSection(deploymentMap, "database")
                    .put("url", props.getProperty("db_url"));
        }

        if (props.containsKey("server_port")) {
            getOrCreateSection(deploymentMap, "server")
                    .put("port", Long.parseLong(props.getProperty("server_port")));
        }

        if (props.containsKey("app_name")) {
            deploymentMap.put("app_name", props.getProperty("app_name"));
        }

        // Write back to deployment.toml
        TomlWriter writer = new TomlWriter();
        try (FileWriter fw = new FileWriter(tomlF)) {
            writer.write(deploymentMap, fw);
        }

        log.info("AFTER UPDATE: " + deploymentMap);
        log.info("deployment.toml updated successfully!");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> getOrCreateSection(
            Map<String, Object> map, String key) {
        return (Map<String, Object>) map.computeIfAbsent(
                key, k -> new LinkedHashMap<>());
    }
}

