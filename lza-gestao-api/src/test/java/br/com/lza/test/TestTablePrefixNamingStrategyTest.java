package br.com.lza.test;

import org.hibernate.boot.model.naming.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestTablePrefixNamingStrategyTest {

    private final TestTablePrefixNamingStrategy namingStrategy = new TestTablePrefixNamingStrategy();

    @Test
    void deveMapearTabelaPessoaParaCatalogoTest() {
        Identifier tableName = namingStrategy.toPhysicalTableName(
                Identifier.toIdentifier("IFXTB001_PESSOA"), null);

        assertEquals("IFXTT003_PESSOAS", tableName.getText());
    }

    @Test
    void deveMapearEnderecoERendaParaCatalogoTest() {
        Identifier endereco = namingStrategy.toPhysicalTableName(
                Identifier.toIdentifier("IFXTB003_ENDERECO"), null);
        Identifier renda = namingStrategy.toPhysicalTableName(
                Identifier.toIdentifier("IFXTB004_RENDAS"), null);

        assertEquals("IFXTT002_ENDERECOS", endereco.getText());
        assertEquals("IFXTT004_RENDAS", renda.getText());
    }

    @Test
    void devePreservarPrefixoExistenteEIdentificadorNulo() {
        Identifier alreadyTestTable = Identifier.toIdentifier("IFXTT002_ENDERECOS");

        assertEquals(Identifier.toIdentifier("IFXTT002_ENDERECOS"),
                namingStrategy.toPhysicalTableName(alreadyTestTable, null));
        assertNull(namingStrategy.toPhysicalTableName(null, null));
    }

    @Test
    void devePreservarAspasDoIdentificador() {
        Identifier tableName = namingStrategy.toPhysicalTableName(
                Identifier.toIdentifier("IFXTB001_PESSOA", true), null);

        assertEquals("IFXTT003_PESSOAS", tableName.getText());
        assertTrue(tableName.isQuoted());
    }
}
