package br.edu.prova.produtos.controller;

import br.edu.prova.produtos.model.Produto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/produtos")
@CrossOrigin(origins = "http://localhost:3000")
public class ProdutoController {

    private final List<Produto> produtos = new ArrayList<>();
    private Long proximoId = 4L;

    public ProdutoController() {
        produtos.add(new Produto(1L, "Notebook Essencial", "Notebook para estudos e trabalho.", 3200.00, "Informática", "https://placehold.co/600x400?text=Notebook"));
        produtos.add(new Produto(2L, "Mouse Sem Fio", "Mouse ergonômico com conexão USB.", 89.90, "Acessórios", "https://placehold.co/600x400?text=Mouse"));
        produtos.add(new Produto(3L, "Teclado Mecânico", "Teclado mecânico para produtividade e jogos.", 249.90, "Acessórios", "https://placehold.co/600x400?text=Teclado"));
    }

    @GetMapping
    public List<Produto> listar() {
        return produtos;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Long id) {
        return buscarNaLista(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /produtos
    @PostMapping
    public ResponseEntity<Produto> cadastrar(@RequestBody Produto produto) {
        produto.setId(proximoId++);
        produtos.add(produto);
        return ResponseEntity.status(HttpStatus.CREATED).body(produto);
    }

    // PUT /produtos/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Produto> atualizar(@PathVariable Long id, @RequestBody Produto produtoAtualizado) {
        return buscarNaLista(id)
                .map(produto -> {
                    produto.setNome(produtoAtualizado.getNome());
                    produto.setDescricao(produtoAtualizado.getDescricao());
                    produto.setPreco(produtoAtualizado.getPreco());
                    produto.setCategoria(produtoAtualizado.getCategoria());
                    produto.setImagemUrl(produtoAtualizado.getImagemUrl());
                    return ResponseEntity.ok(produto);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE /produtos/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        boolean removido = produtos.removeIf(produto -> produto.getId().equals(id));
        return removido ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    private Optional<Produto> buscarNaLista(Long id) {
        return produtos.stream()
                .filter(produto -> produto.getId().equals(id))
                .findFirst();
    }
}
