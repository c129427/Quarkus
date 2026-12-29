package br.com.lza.dto;

import br.com.lza.model.Endereco;

public record EnderecoResponse(Long id, String logradouro, String numero, String complemento,
                               String bairro, String cidade, String uf, String cep) {
    public static EnderecoResponse de(Endereco endereco) {
        if (endereco == null) {
            return null;
        }
        return new EnderecoResponse(endereco.id, endereco.logradouro, endereco.numero,
                endereco.complemento, endereco.bairro, endereco.cidade, endereco.estado, endereco.cep);
    }
}
