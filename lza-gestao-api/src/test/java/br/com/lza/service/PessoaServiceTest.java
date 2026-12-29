package br.com.lza.service;

import br.com.lza.dto.PessoaRequest;
import br.com.lza.exception.ConflitoException;
import br.com.lza.model.Pessoa;
import br.com.lza.model.SituacaoPessoa;
import br.com.lza.repository.PessoaRepository;
import br.com.lza.repository.RendaRepository;
import jakarta.ws.rs.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PessoaServiceTest {

    private PessoaService service;
    private PessoaRepository pessoas;
    private RendaRepository rendas;

    @BeforeEach
    void setUp() {
        service = new PessoaService();
        pessoas = mock(PessoaRepository.class);
        rendas = mock(RendaRepository.class);
        service.pessoas = pessoas;
        service.rendas = rendas;
    }

    @Test
    void criaPessoaNormalizandoCpfENome() {
        when(pessoas.buscarPorCpf("52998224725")).thenReturn(Optional.empty());
        PessoaRequest request = new PessoaRequest("529.982.247-25", " Ana ",
                LocalDate.of(1990, 1, 2), SituacaoPessoa.ATIVA);

        Pessoa criada = service.criar(request);

        assertEquals("52998224725", criada.cpf);
        assertEquals("Ana", criada.nome);
        verify(pessoas).persist(criada);
    }

    @Test
    void rejeitaCpfInvalidoEDuplicado() {
        PessoaRequest invalida = new PessoaRequest("11111111111", "Ana",
                LocalDate.of(1990, 1, 2), SituacaoPessoa.ATIVA);
        BadRequestException erroCpf = assertThrows(BadRequestException.class, () -> service.criar(invalida));
        assertEquals("O campo cpf possui um valor inválido.", erroCpf.getMessage());
        PessoaRequest cpfMalformado = new PessoaRequest("123", "Ana",
                LocalDate.of(1990, 1, 2), SituacaoPessoa.ATIVA);
        BadRequestException erroCpfMalformado = assertThrows(
                BadRequestException.class, () -> service.criar(cpfMalformado));
        assertEquals("O campo cpf possui um valor inválido.", erroCpfMalformado.getMessage());
        verify(pessoas, never()).buscarPorCpf(any());

        when(pessoas.buscarPorCpf("52998224725")).thenReturn(Optional.of(new Pessoa()));
        PessoaRequest duplicada = new PessoaRequest("52998224725", "Ana",
                LocalDate.of(1990, 1, 2), SituacaoPessoa.ATIVA);
        ConflitoException erroDuplicado = assertThrows(ConflitoException.class, () -> service.criar(duplicada));
        assertEquals("O registro informado já existe.", erroDuplicado.getMessage());
        verify(pessoas, never()).persist(any(Pessoa.class));
    }
}
