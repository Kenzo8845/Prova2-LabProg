package br.uel.api.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import br.uel.api.dto.PedidoRequest;
import br.uel.api.exception.ApiException;
import br.uel.api.model.Pedido;
import br.uel.api.model.Produto;
import br.uel.api.repository.PedidoRepository;
import br.uel.api.repository.ProdutoRepository;
import jakarta.transaction.Transactional;


@Service
public class PedidoService {
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    public Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pedido " + id + " não encontrado"));
    }

    @Transactional
    public Pedido criar(PedidoRequest request) {
        Produto produto = produtoRepository.findById(request.produtoId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Produto " + request.produtoId() + " não encontrado"));
        if (produto.getEstoque() < request.quantidade()) {
            throw new ApiException(HttpStatus.CONFLICT, "Estoque insuficiente: disponível " + produto.getEstoque());
        }
        produto.setEstoque(produto.getEstoque() - request.quantidade());
        produtoRepository.save(produto);
        Pedido pedido = new Pedido();
        pedido.setData(LocalDateTime.now());
        pedido.setProduto(produto);
        pedido.setQuantidade(request.quantidade());
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public void cancelar(Long id) {
        Pedido pedido = buscar(id);
        Produto produto = pedido.getProduto();
        produto.setEstoque(produto.getEstoque() + pedido.getQuantidade());
        produtoRepository.save(produto);
        pedidoRepository.delete(pedido);
    }
}