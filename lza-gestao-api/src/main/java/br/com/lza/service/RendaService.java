package br.com.lza.service;

import br.com.lza.CodigoMensagem;
import br.com.lza.Mensagens;
import br.com.lza.dto.RendaRequest;
import br.com.lza.exception.ConflitoException;
import br.com.lza.exception.EntidadeNaoEncontradaException;
import br.com.lza.model.Pessoa;
import br.com.lza.model.Renda;
import br.com.lza.repository.PessoaRepository;
import br.com.lza.repository.RendaRepository;
import br.com.lza.validation.CpfValidator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import org.jboss.logging.Logger;

import java.util.List;

@ApplicationScoped
public class RendaService {

    private static final Logger LOG = Logger.getLogger(RendaService.class);

    @Inject
    PessoaRepository pessoas;

    @Inject
    RendaRepository rendas;

    @Transactional
    public Renda criar(String cpfInformado, RendaRequest request) {
        Pessoa pessoa = buscarPessoa(cpfInformado);
        verificarPeriodo(request, pessoa.id, null);
        Renda renda = new Renda();
        renda.pessoa = pessoa;
        copiarDados(request, renda);
        rendas.persist(renda);
        LOG.infof("Renda cadastrada. id=%s pessoaId=%s periodo=%02d/%d",
                renda.id, pessoa.id, renda.mes, renda.ano);
        return renda;
    }

    @Transactional
    public List<Renda> listar(String cpfInformado) {
        Pessoa pessoa = buscarPessoa(cpfInformado);
        return rendas.listarPorCpf(pessoa.cpf);
    }

    @Transactional
    public Renda atualizar(String cpfInformado, Long rendaId, RendaRequest request) {
        Pessoa pessoa = buscarPessoa(cpfInformado);
        Renda renda = rendas.find("id = ?1 and pessoa.id = ?2", rendaId, pessoa.id).firstResultOptional()
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                        Mensagens.obter(CodigoMensagem.REGISTRO_NAO_ENCONTRADO)));
        verificarPeriodo(request, pessoa.id, rendaId);
        copiarDados(request, renda);
        LOG.infof("Renda atualizada. id=%s pessoaId=%s periodo=%02d/%d",
                renda.id, pessoa.id, renda.mes, renda.ano);
        return renda;
    }

    @Transactional
    public void excluir(String cpfInformado, Long rendaId) {
        Pessoa pessoa = buscarPessoa(cpfInformado);
        Renda renda = rendas.find("id = ?1 and pessoa.id = ?2", rendaId, pessoa.id).firstResultOptional()
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                        Mensagens.obter(CodigoMensagem.REGISTRO_NAO_ENCONTRADO)));
        rendas.delete(renda);
        LOG.infof("Renda excluida. id=%s pessoaId=%s", rendaId, pessoa.id);
    }

    private Pessoa buscarPessoa(String cpfInformado) {
        String cpf;
        try {
            cpf = CpfValidator.normalizar(cpfInformado);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException(Mensagens.obter(CodigoMensagem.VALOR_INVALIDO, "cpf"));
        }
        if (!CpfValidator.validar(cpf)) {
            throw new BadRequestException(Mensagens.obter(CodigoMensagem.VALOR_INVALIDO, "cpf"));
        }
        return pessoas.buscarPorCpf(cpf)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                        Mensagens.obter(CodigoMensagem.REGISTRO_NAO_ENCONTRADO)));
    }

    private void verificarPeriodo(RendaRequest request, Long pessoaId, Long ignorarId) {
        if (rendas.existeNoPeriodo(pessoaId, request.mes(), request.ano(), ignorarId)) {
            throw new ConflitoException(Mensagens.obter(CodigoMensagem.REGISTRO_JA_EXISTE));
        }
    }

    private void copiarDados(RendaRequest request, Renda renda) {
        renda.mes = request.mes();
        renda.ano = request.ano();
        renda.valor = request.valor();
    }
}
