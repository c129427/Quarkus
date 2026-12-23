package com.giba.test;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

public class TestTablePrefixNamingStrategy extends PhysicalNamingStrategyStandardImpl {

    private static final String PREFIX = "test_";

    @Override
    public Identifier toPhysicalTableName(Identifier logicalName, JdbcEnvironment jdbcEnvironment) {
        if (logicalName == null || logicalName.getText().startsWith(PREFIX)) {
            return logicalName;
        }

        return Identifier.toIdentifier(PREFIX + logicalName.getText(), logicalName.isQuoted());
    }
}