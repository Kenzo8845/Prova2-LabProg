package br.uel.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.uel.api.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    boolean existsByProdutoId(Long produtoId);
}
