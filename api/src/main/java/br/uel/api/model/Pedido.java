package br.uel.api.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
public class Pedido {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

private LocalDateTime data;

@ManyToOne(optional = false)
@JoinColumn(name = "produto_id") // Relaçacão varios pra 1, a fk vai pro lado do 1.
private Produto produto;

@NotNull
@Min(1)
private Integer quantidade;
}