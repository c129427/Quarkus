package br.com.lza;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.h2.tools.RunScript;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

public class IfxTestSchemaResource implements QuarkusTestResourceLifecycleManager {

    static final String SERVIDOR_H2_OFFLINE =
            "O  SERVIDOR 192.168.18.27:9092 ESTÁ OFFLINE IMPOSSÍVEL acessar o H2";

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
            if (e instanceof SQLException sqlException && servidorH2Offline(sqlException)) {
                throw new IllegalStateException(SERVIDOR_H2_OFFLINE);
            }
            throw new IllegalStateException("Não foi possível preparar as tabelas IFXTT no H2 de teste", e);
        }
    }

    static boolean servidorH2Offline(SQLException exception) {
        for (Throwable causa = exception; causa != null; causa = causa.getCause()) {
            if (causa instanceof SocketTimeoutException
                    || causa instanceof ConnectException
                    || causa instanceof NoRouteToHostException
                    || causa instanceof UnknownHostException) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void stop() {
    }
}
