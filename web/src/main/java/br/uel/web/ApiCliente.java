package br.uel.web;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;



@Component
public class ApiCliente {
    private final RestClient client;

    public ApiCliente(@Value("${api.url}") String url) {
        this.client = RestClient.create(url);
    }

    public List<Map<String, Object>> listarProdutos() {
        return executar(() -> client.get().uri("/produtos").retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() { })
        );
    }

    public Map<String, Object> buscarProduto(Long id) {
        return executar(() -> client.get().uri("/produtos/{id}", id).retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() { })
            );
    }

    public void criarProduto(Map<String, String> dados) {
        executar(() -> client.post().uri("/produtos").contentType(MediaType.APPLICATION_JSON)
                .body(dados).retrieve().toBodilessEntity());
    }

    public void atualizarProduto(Long id, Map<String, String> dados) {
        executar(() -> client.put().uri("/produtos/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .body(dados).retrieve().toBodilessEntity());
    }

    public void removerProduto(Long id) {
        executar(() -> client.delete().uri("/produtos/{id}", id).retrieve().toBodilessEntity());
    }

    public List<Map<String, Object>> listarPedidos() {
        return executar(() -> client.get().uri("/pedidos").retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() { })
            );
    }

    private <T> T executar(Supplier<T> chamada) {
        try {
            return chamada.get();
        } catch (RestClientResponseException e) {
            throw new ErroApiException(montarMensagem(e));
        } catch (ResourceAccessException e) {
            throw new ErroApiException("API fora do ar ou inacessível");
        }
    }

    private String montarMensagem(RestClientResponseException e) {
        try {
            Map<?, ?> corpo = e.getResponseBodyAs(Map.class);
            String texto = String.valueOf(corpo.get("erro"));
            if (corpo.get("campos") instanceof Map<?, ?> campos && !campos.isEmpty()) {
                texto += " (" + campos.entrySet().stream()
                        .map(c -> c.getKey() + ": " + c.getValue())
                        .collect(Collectors.joining("; ")) + ")";
            }
            return texto;
        } catch (Exception ex) {
            return "Erro " + e.getStatusCode().value() + " ao chamar a API";
        }
    }
}