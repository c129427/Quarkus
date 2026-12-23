package com.giba.test;

import org.hibernate.boot.model.naming.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestTablePrefixNamingStrategyTest {

    private final TestTablePrefixNamingStrategy namingStrategy = new TestTablePrefixNamingStrategy();

    @Test
    void deveAdicionarPrefixoTestNasTabelas() {
        Identifier tableName = namingStrategy.toPhysicalTableName(Identifier.toIdentifier("pessoas"), null);

        assertEquals("test_pessoas", tableName.getText());
    }

    @Test
    void devePreservarPrefixoExistenteEIdentificadorNulo() {
        Identifier alreadyPrefixed = Identifier.toIdentifier("test_pessoas");

        assertEquals(alreadyPrefixed, namingStrategy.toPhysicalTableName(alreadyPrefixed, null));
        assertNull(namingStrategy.toPhysicalTableName(null, null));
    }

    @Test
    void devePreservarAspasDoIdentificador() {
        Identifier tableName = namingStrategy.toPhysicalTableName(Identifier.toIdentifier("pessoas", true), null);

        assertEquals("test_pessoas", tableName.getText());
        assertTrue(tableName.isQuoted());
    }
}
