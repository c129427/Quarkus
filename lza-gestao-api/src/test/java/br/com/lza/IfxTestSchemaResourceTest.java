package br.com.lza;

import org.junit.jupiter.api.Test;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IfxTestSchemaResourceTest {

    @Test
    void identificaServidorH2OfflinePorTimeoutDeConexao() {
        SQLException exception = new SQLException("Conexão interrompida",
                new SocketTimeoutException("Connect timed out"));

        assertTrue(IfxTestSchemaResource.servidorH2Offline(exception));
        assertEquals(
                "O  SERVIDOR 192.168.18.27:9092 ESTÁ OFFLINE IMPOSSÍVEL acessar o H2",
                IfxTestSchemaResource.SERVIDOR_H2_OFFLINE);
    }

    @Test
    void identificaConexaoRecusadaComoServidorH2Offline() {
        SQLException exception = new SQLException("Conexão recusada",
                new ConnectException("Connection refused"));

        assertTrue(IfxTestSchemaResource.servidorH2Offline(exception));
    }

    @Test
    void naoClassificaErroSqlComoServidorOffline() {
        SQLException exception = new SQLException("Tabela inexistente", "42S02");

        assertFalse(IfxTestSchemaResource.servidorH2Offline(exception));
    }
}
