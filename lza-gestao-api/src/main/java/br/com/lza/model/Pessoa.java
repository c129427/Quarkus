package br.com.lza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(name = "IFXTB001_PESSOA", schema = "IFX",
        uniqueConstraints = @UniqueConstraint(name = "UQ_IFXTB001_CPF", columnNames = "CPF"))
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "CPF", nullable = false, length = 11)
    public String cpf;

    @Column(name = "NOME", nullable = false, length = 150)
    public String nome;

    @Column(name = "DATA_NASCIMENTO")
    public LocalDate dataNascimento;

    @Enumerated(EnumType.STRING)
    @Column(name = "SITUACAO", nullable = false, length = 10)
    public SituacaoPessoa situacao;

    @OneToOne(cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ENDERECO_ID", unique = true,
            foreignKey = @ForeignKey(name = "FK_PESSOA_ENDERECO_001"))
    public Endereco endereco;
}
