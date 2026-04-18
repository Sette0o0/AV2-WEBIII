package com.autobots.automanager.controles;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.autobots.automanager.entidades.Servico;
import com.autobots.automanager.modelos.AdicionadorLinkServico;
import com.autobots.automanager.repositorios.ServicoRepositorio;

@RestController
@RequestMapping("/servicos")
public class ServicoControle {

    @Autowired
    private ServicoRepositorio repositorio;

    @Autowired
    private AdicionadorLinkServico adicionadorLink;

    @GetMapping("/{id}")
    public ResponseEntity<Servico> obterServico(@PathVariable long id) {
        Optional<Servico> resultado = repositorio.findById(id);
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        Servico servico = resultado.get();
        adicionadorLink.adicionarLink(servico);
        return new ResponseEntity<>(servico, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<Servico>> obterServicos() {
        List<Servico> servicos = repositorio.findAll();
        if (servicos.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        adicionadorLink.adicionarLink(servicos);
        return new ResponseEntity<>(servicos, HttpStatus.OK);
    }

    @PostMapping("/cadastro")
    public ResponseEntity<Servico> cadastrarServico(@RequestBody Servico servico) {
        if (servico.getId() != null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Servico salvo = repositorio.save(servico);
        adicionadorLink.adicionarLink(salvo);
        return new ResponseEntity<>(salvo, HttpStatus.CREATED);
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<Servico> atualizarServico(@PathVariable long id, @RequestBody Servico atualizacao) {
        Optional<Servico> resultado = repositorio.findById(id);
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        Servico servico = resultado.get();
        if (atualizacao.getNome() != null && !atualizacao.getNome().isBlank()) {
            servico.setNome(atualizacao.getNome());
        }
        if (atualizacao.getDescricao() != null && !atualizacao.getDescricao().isBlank()) {
            servico.setDescricao(atualizacao.getDescricao());
        }
        if (atualizacao.getPreco() != null) {
            servico.setPreco(atualizacao.getPreco());
        }
        Servico atualizado = repositorio.save(servico);
        adicionadorLink.adicionarLink(atualizado);
        return new ResponseEntity<>(atualizado, HttpStatus.OK);
    }

    @DeleteMapping("/excluir/{id}")
    public ResponseEntity<?> excluirServico(@PathVariable long id) {
        Optional<Servico> resultado = repositorio.findById(id);
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        repositorio.deleteById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
