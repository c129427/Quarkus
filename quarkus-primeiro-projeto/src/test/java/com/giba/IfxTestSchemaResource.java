package com.giba;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.h2.tools.RunScript;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

public class IfxTestSchemaResource implements QuarkusTestResourceLifecycleManager {

    private static final String JDBC_URL =
            "jdbc:h2:tcp://192.168.18.27:9092/C:/Transferencia/H2/gestao;IFEXISTS=TRUE";

    @Override
    public Map<String, String> start() {
        try (Connection connection = DriverManager.getConnection(JDBC_URL, "sa", "");
             InputStream script = getClass().getResourceAsStream("/db/test-schema.sql")) {
            if (script == null) {
                throw new IllegalStateException("Não foi encontrado o script db/test-schema.sql");
            }
            RunScript.execute(connection, new InputStreamReader(script, StandardCharsets.UTF_8));
            return Map.of();
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Não foi possível preparar as tabelas IFXTT no H2 de teste", e);
        }
    }

    @Override
    public void stop() {
    }
}
