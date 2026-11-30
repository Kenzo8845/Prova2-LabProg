package br.uel.web;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;



@Controller
@RequestMapping("/produtos")
public class ProdutoController {
    private final ApiCliente api;

    public ProdutoController(ApiCliente api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model model) {
        try {
            model.addAttribute("produtos", api.listarProdutos());
        } catch (ErroApiException e) {
            model.addAttribute("produtos", List.of());
            model.addAttribute("erro", e.getMessage());
        }
        return "produtos";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("produto", new HashMap<String, Object>());
        model.addAttribute("titulo", "Novo produto");
        model.addAttribute("acao", "/produtos");
        return "produto-form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("produto", api.buscarProduto(id));
            model.addAttribute("titulo", "Editar produto");
            model.addAttribute("acao", "/produtos/" + id);
            return "produto-form";
        } catch (ErroApiException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/produtos";
        }
    }

    @PostMapping
    public String criar(@RequestParam Map<String, String> form, Model model, RedirectAttributes redirect) {
        try {
            api.criarProduto(form);
            redirect.addFlashAttribute("sucesso", "Produto cadastrado");
            return "redirect:/produtos";
        } catch (ErroApiException e) {
            model.addAttribute("produto", form);
            model.addAttribute("titulo", "Novo produto");
            model.addAttribute("acao", "/produtos");
            model.addAttribute("erro", e.getMessage());
            return "produto-form";
        }
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id, @RequestParam Map<String, String> form, Model model, RedirectAttributes redirect) {
        try {
            api.atualizarProduto(id, form);
            redirect.addFlashAttribute("sucesso", "Produto atualizado");
            return "redirect:/produtos";
        } catch (ErroApiException e) {
            model.addAttribute("produto", form);
            model.addAttribute("titulo", "Editar produto");
            model.addAttribute("acao", "/produtos/" + id);
            model.addAttribute("erro", e.getMessage());
            return "produto-form";
        }
    }

    @PostMapping("/{id}/remover")
    public String remover(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            api.removerProduto(id);
            redirect.addFlashAttribute("sucesso", "Produto removido");
        } catch (ErroApiException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/produtos";
    }
}