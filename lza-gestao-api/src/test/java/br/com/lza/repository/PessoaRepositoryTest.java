package br.com.lza.repository;

import br.com.lza.model.Pessoa;
import br.com.lza.model.SituacaoPessoa;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.common.QuarkusTestResource;
import br.com.lza.IfxTestSchemaResource;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(IfxTestSchemaResource.class)
class PessoaRepositoryTest {

    @Inject
    PessoaRepository repository;

    @Test
    @TestTransaction
    void buscaPessoaPorCpf() {
        Pessoa pessoa = new Pessoa();
        pessoa.cpf = "52998224725";
        pessoa.nome = "Ana";
        pessoa.dataNascimento = LocalDate.of(1990, 1, 2);
        pessoa.situacao = SituacaoPessoa.ATIVA;
        repository.persist(pessoa);

        assertEquals(pessoa, repository.buscarPorCpf(pessoa.cpf).orElseThrow());
        assertTrue(repository.buscarPorCpf("11111111111").isEmpty());
    }

    @Test
    @TestTransaction
    void listaPessoasPorIdDescendente() {
        Pessoa primeira = criarPessoa("52998224725", "Ana");
        Pessoa segunda = criarPessoa("52998224736", "Carlos");

        repository.persist(primeira);
        repository.persist(segunda);

        List<Pessoa> resultado = repository.listarPorIdDecrescente().stream()
                .filter(pessoa -> pessoa.cpf.equals(primeira.cpf) || pessoa.cpf.equals(segunda.cpf))
                .toList();

        assertEquals(2, resultado.size());
        assertEquals(segunda.id, resultado.get(0).id);
        assertEquals(primeira.id, resultado.get(1).id);
    }

    private Pessoa criarPessoa(String cpf, String nome) {
        Pessoa pessoa = new Pessoa();
        pessoa.cpf = cpf;
        pessoa.nome = nome;
        pessoa.dataNascimento = LocalDate.of(1990, 1, 2);
        pessoa.situacao = SituacaoPessoa.ATIVA;
        return pessoa;
    }
}
