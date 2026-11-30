package br.uel.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/pedidos")
public class PedidoController {
    private final ApiCliente api;

    public PedidoController(ApiCliente api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model model) {
        try {
            model.addAttribute("pedidos", api.listarPedidos());
        } catch (ErroApiException e) {
            model.addAttribute("pedidos", List.of());
            model.addAttribute("erro", e.getMessage());
        }
        return "pedidos";
    }
}