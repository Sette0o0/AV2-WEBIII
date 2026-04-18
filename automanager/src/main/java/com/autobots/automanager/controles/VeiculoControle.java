package com.autobots.automanager.controles;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.autobots.automanager.entidades.Veiculo;
import com.autobots.automanager.modelos.AdicionadorLinkVeiculo;
import com.autobots.automanager.repositorios.VeiculoRepositorio;

@RestController
@RequestMapping("/veiculos")
public class VeiculoControle {

    @Autowired
    private VeiculoRepositorio repositorio;

    @Autowired
    private AdicionadorLinkVeiculo adicionadorLink;

    // Nível 1: URI única por recurso /veiculos/{id}
    // Nível 2: GET com semântica de leitura
    // Nível 3: HATEOAS - link para lista
    @GetMapping("/{id}")
    public ResponseEntity<Veiculo> obterVeiculo(@PathVariable long id) {
        Optional<Veiculo> resultado = repositorio.findById(id);
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        Veiculo veiculo = resultado.get();
        adicionadorLink.adicionarLink(veiculo);
        return new ResponseEntity<>(veiculo, HttpStatus.OK);
    }

    // Nível 3: HATEOAS - link próprio por item
    @GetMapping
    public ResponseEntity<List<Veiculo>> obterVeiculos() {
        List<Veiculo> veiculos = repositorio.findAll();
        if (veiculos.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        adicionadorLink.adicionarLink(veiculos);
        return new ResponseEntity<>(veiculos, HttpStatus.OK);
    }

    // Nível 2: POST para criação, retorna 201 Created
    @PostMapping("/cadastro")
    public ResponseEntity<Veiculo> cadastrarVeiculo(@RequestBody Veiculo veiculo) {
        if (veiculo.getId() != null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Veiculo salvo = repositorio.save(veiculo);
        adicionadorLink.adicionarLink(salvo);
        return new ResponseEntity<>(salvo, HttpStatus.CREATED);
    }

    // Nível 2: PUT para atualização total, retorna 200 OK
    @PutMapping("/atualizar/{id}")
    public ResponseEntity<Veiculo> atualizarVeiculo(@PathVariable long id, @RequestBody Veiculo atualizacao) {
        Optional<Veiculo> resultado = repositorio.findById(id);
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        Veiculo veiculo = resultado.get();
        if (atualizacao.getModelo() != null && !atualizacao.getModelo().isBlank()) {
            veiculo.setModelo(atualizacao.getModelo());
        }
        if (atualizacao.getMarca() != null && !atualizacao.getMarca().isBlank()) {
            veiculo.setMarca(atualizacao.getMarca());
        }
        if (atualizacao.getPlaca() != null && !atualizacao.getPlaca().isBlank()) {
            veiculo.setPlaca(atualizacao.getPlaca());
        }
        if (atualizacao.getAno() != null) {
            veiculo.setAno(atualizacao.getAno());
        }
        Veiculo atualizado = repositorio.save(veiculo);
        adicionadorLink.adicionarLink(atualizado);
        return new ResponseEntity<>(atualizado, HttpStatus.OK);
    }

    // Nível 2: DELETE para exclusão, retorna 200 OK
    @DeleteMapping("/excluir/{id}")
    public ResponseEntity<?> excluirVeiculo(@PathVariable long id) {
        Optional<Veiculo> resultado = repositorio.findById(id);
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        repositorio.deleteById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
