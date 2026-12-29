package br.com.lza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "IFXTB003_ENDERECO", schema = "IFX")
public class Endereco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "LOGRADOURO", nullable = false, length = 150)
    public String logradouro;

    @Column(name = "NUMERO", nullable = false, length = 20)
    public String numero;

    @Column(name = "COMPLEMENTO", length = 100)
    public String complemento;

    @Column(name = "BAIRRO", nullable = false, length = 100)
    public String bairro;

    @Column(name = "CIDADE", nullable = false, length = 100)
    public String cidade;

    @Column(name = "UF", columnDefinition = "CHAR(2)", nullable = false, length = 2)
    public String estado;

    @Column(name = "CEP", nullable = false, length = 8)
    public String cep;
}
