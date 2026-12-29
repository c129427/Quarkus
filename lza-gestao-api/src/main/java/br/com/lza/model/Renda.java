package br.com.lza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(name = "IFXTB004_RENDAS", schema = "IFX", uniqueConstraints = @UniqueConstraint(
        name = "UQ_IFXTB004_RENDAS_PESSOA_PERIODO", columnNames = {"PESSOA_ID", "MES", "ANO"}))
public class Renda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "PESSOA_ID", nullable = false,
            foreignKey = @ForeignKey(name = "FK_RENDAS_PESSOA_001"))
    public Pessoa pessoa;

    @Column(nullable = false)
    public Integer mes;

    @Column(nullable = false)
    public Integer ano;

    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal valor;
}
