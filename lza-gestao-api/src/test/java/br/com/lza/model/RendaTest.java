package br.com.lza.model;

import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RendaTest {

    @Test
    void mapeiaUnicidadeDoPeriodoEAssociacaoObrigatoria() throws ReflectiveOperationException {
        assertEquals("IFXTB004_RENDAS", Renda.class.getAnnotation(Table.class).name());
        assertEquals("IFX", Renda.class.getAnnotation(Table.class).schema());
        assertTrue(java.util.Arrays.stream(Renda.class.getAnnotation(Table.class).uniqueConstraints())
                .anyMatch(constraint -> java.util.Arrays.asList(constraint.columnNames())
                        .containsAll(java.util.List.of("PESSOA_ID", "MES", "ANO"))));
        assertFalse(Renda.class.getField("pessoa").getAnnotation(ManyToOne.class).optional());
        JoinColumn joinColumn = Renda.class.getField("pessoa").getAnnotation(JoinColumn.class);
        assertEquals("PESSOA_ID", joinColumn.name());
        assertEquals("FK_RENDAS_PESSOA_001", joinColumn.foreignKey().name());
    }
}
