package br.com.lza.model;

import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PessoaTest {

    @Test
    void mapeiaCpfUnicoEEnderecoUmParaUm() throws ReflectiveOperationException {
        assertEquals("IFXTB001_PESSOA", Pessoa.class.getAnnotation(Table.class).name());
        assertEquals("IFX", Pessoa.class.getAnnotation(Table.class).schema());
        UniqueConstraint[] constraints = Pessoa.class.getAnnotation(Table.class).uniqueConstraints();
        assertTrue(java.util.Arrays.stream(constraints)
                .anyMatch(constraint -> java.util.Arrays.asList(constraint.columnNames()).contains("CPF")));
        assertTrue(Pessoa.class.getField("endereco").getAnnotation(OneToOne.class).orphanRemoval());
        JoinColumn joinColumn = Pessoa.class.getField("endereco").getAnnotation(JoinColumn.class);
        assertEquals("ENDERECO_ID", joinColumn.name());
        assertEquals("FK_PESSOA_ENDERECO_001", joinColumn.foreignKey().name());
    }
}
