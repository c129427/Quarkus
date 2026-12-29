package br.com.lza.test;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

import java.util.Map;

public class TestTablePrefixNamingStrategy extends PhysicalNamingStrategyStandardImpl {

    private static final Map<String, String> TEST_TABLE_NAMES = Map.of(
            "IFXTB001_PESSOA", "IFXTT003_PESSOAS",
            "IFXTB003_ENDERECO", "IFXTT002_ENDERECOS",
            "IFXTB004_RENDAS", "IFXTT004_RENDAS");

    @Override
    public Identifier toPhysicalTableName(Identifier logicalName, JdbcEnvironment jdbcEnvironment) {
        if (logicalName == null) {
            return logicalName;
        }

        String tableName = TEST_TABLE_NAMES.getOrDefault(logicalName.getText(), logicalName.getText());
        return Identifier.toIdentifier(tableName, logicalName.isQuoted());
    }
}