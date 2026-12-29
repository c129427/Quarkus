package br.com.lza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class EnderecoTest {

    @Test
    void mapeiaEntidadeETamanhoDoCep() throws ReflectiveOperationException {
        assertNotNull(Endereco.class.getAnnotation(Entity.class));
        assertEquals("IFXTB003_ENDERECO", Endereco.class.getAnnotation(Table.class).name());
        assertEquals("IFX", Endereco.class.getAnnotation(Table.class).schema());
        Column uf = Endereco.class.getField("estado").getAnnotation(Column.class);
        assertEquals("UF", uf.name());
        assertEquals("CHAR(2)", uf.columnDefinition());
        assertEquals(8, Endereco.class.getField("cep").getAnnotation(Column.class).length());
    }
}
