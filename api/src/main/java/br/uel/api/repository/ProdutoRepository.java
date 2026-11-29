package br.uel.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.uel.api.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
} 