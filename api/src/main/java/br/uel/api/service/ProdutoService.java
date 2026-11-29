package br.uel.api.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import br.uel.api.exception.ApiException;
import br.uel.api.model.Produto;
import br.uel.api.repository.PedidoRepository;
import br.uel.api.repository.ProdutoRepository;


@Service
public class ProdutoService {
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    public ProdutoService(ProdutoRepository produtoRepository, PedidoRepository pedidoRepository) {
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    public List<Produto> listar() {
        return produtoRepository.findAll();
    }

    public Produto buscar(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Produto " + id + " não encontrado"));
    }

    public Produto criar(Produto produto) {
        produto.setId(null);
        return produtoRepository.save(produto);
    }

    public Produto atualizar(Long id, Produto dados) {
        Produto existente = buscar(id);
        existente.setNome(dados.getNome());
        existente.setDescricao(dados.getDescricao());
        existente.setPreco(dados.getPreco());
        existente.setEstoque(dados.getEstoque());
        return produtoRepository.save(existente);
    }

    public void remover(Long id) {
        buscar(id);
        if (pedidoRepository.existsByProdutoId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Produto " + id + " não pode ser removido porque está em pedidos");
        }
        produtoRepository.deleteById(id);
    }
}