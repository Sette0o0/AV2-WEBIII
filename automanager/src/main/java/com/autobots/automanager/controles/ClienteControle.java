package com.autobots.automanager.controles;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.autobots.automanager.entidades.Cliente;
import com.autobots.automanager.modelos.AdicionadorLinkCliente;
import com.autobots.automanager.modelos.ClienteAtualizador;
import com.autobots.automanager.repositorios.ClienteRepositorio;

@RestController
@RequestMapping("/clientes")
public class ClienteControle {

    @Autowired
    private ClienteRepositorio repositorio;

    @Autowired
    private AdicionadorLinkCliente adicionadorLink;

    // Nível 1: URI única /clientes/{id}
    // Nível 2: GET semântico, 200 OK ou 404 Not Found
    // Nível 3: HATEOAS - link para lista de clientes
    @GetMapping("/{id}")
    public ResponseEntity<Cliente> obterCliente(@PathVariable long id) {
        Optional<Cliente> resultado = repositorio.findById(id);
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        Cliente cliente = resultado.get();
        adicionadorLink.adicionarLink(cliente);
        return new ResponseEntity<>(cliente, HttpStatus.OK);
    }

    // Nível 3: HATEOAS - link próprio por cliente na lista
    @GetMapping
    public ResponseEntity<List<Cliente>> obterClientes() {
        List<Cliente> clientes = repositorio.findAll();
        if (clientes.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        adicionadorLink.adicionarLink(clientes);
        return new ResponseEntity<>(clientes, HttpStatus.OK);
    }

    // Nível 2: POST para criação, retorna 201 Created
    @PostMapping("/cadastro")
    public ResponseEntity<Cliente> cadastrarCliente(@RequestBody Cliente cliente) {
        if (cliente.getId() != null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Cliente salvo = repositorio.save(cliente);
        adicionadorLink.adicionarLink(salvo);
        return new ResponseEntity<>(salvo, HttpStatus.CREATED);
    }

    // Nível 2: PUT para atualização, retorna 200 OK
    @PutMapping("/atualizar/{id}")
    public ResponseEntity<Cliente> atualizarCliente(@PathVariable long id, @RequestBody Cliente atualizacao) {
        Optional<Cliente> resultado = repositorio.findById(id);
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        Cliente cliente = resultado.get();
        ClienteAtualizador atualizador = new ClienteAtualizador();
        atualizador.atualizar(cliente, atualizacao);
        Cliente atualizado = repositorio.save(cliente);
        adicionadorLink.adicionarLink(atualizado);
        return new ResponseEntity<>(atualizado, HttpStatus.OK);
    }

    // Nível 2: DELETE semântico, retorna 200 OK ou 404
    @DeleteMapping("/excluir/{id}")
    public ResponseEntity<?> excluirCliente(@PathVariable long id) {
        Optional<Cliente> resultado = repositorio.findById(id);
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        repositorio.deleteById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
