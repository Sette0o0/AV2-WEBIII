package com.autobots.automanager;

import java.util.Calendar;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Cliente;
import com.autobots.automanager.entidades.Documento;
import com.autobots.automanager.entidades.Endereco;
import com.autobots.automanager.entidades.Servico;
import com.autobots.automanager.entidades.Telefone;
import com.autobots.automanager.entidades.Veiculo;
import com.autobots.automanager.repositorios.ClienteRepositorio;
import com.autobots.automanager.repositorios.ServicoRepositorio;
import com.autobots.automanager.repositorios.VeiculoRepositorio;

@SpringBootApplication
public class AutomanagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutomanagerApplication.class, args);
    }

    @Component
    public static class Runner implements ApplicationRunner {

        @Autowired
        public ClienteRepositorio clienteRepositorio;

        @Autowired
        public VeiculoRepositorio veiculoRepositorio;

        @Autowired
        public ServicoRepositorio servicoRepositorio;

        @Override
        public void run(ApplicationArguments args) throws Exception {
            // --- Cliente inicial ---
            Calendar calendario = Calendar.getInstance();
            calendario.set(2002, 05, 15);

            Cliente cliente = new Cliente();
            cliente.setNome("Pedro Alcantara de Braganca e Bourbon");
            cliente.setDataCadastro(Calendar.getInstance().getTime());
            cliente.setDataNascimento(calendario.getTime());
            cliente.setNomeSocial("Dom Pedro");

            Telefone telefone = new Telefone();
            telefone.setDdd("21");
            telefone.setNumero("981234576");
            cliente.getTelefones().add(telefone);

            Endereco endereco = new Endereco();
            endereco.setEstado("Rio de Janeiro");
            endereco.setCidade("Rio de Janeiro");
            endereco.setBairro("Copacabana");
            endereco.setRua("Avenida Atlantica");
            endereco.setNumero("1702");
            endereco.setCodigoPostal("22021001");
            endereco.setInformacoesAdicionais("Hotel Copacabana Palace");
            cliente.setEndereco(endereco);

            Documento rg = new Documento();
            rg.setTipo("RG");
            rg.setNumero("1500");

            Documento cpf = new Documento();
            cpf.setTipo("CPF");
            cpf.setNumero("00000000001");

            cliente.getDocumentos().add(rg);
            cliente.getDocumentos().add(cpf);
            clienteRepositorio.save(cliente);

            Veiculo veiculo = new Veiculo();
            veiculo.setMarca("Volkswagen");
            veiculo.setModelo("Gol");
            veiculo.setPlaca("ABC-1234");
            veiculo.setAno(2020);
            veiculoRepositorio.save(veiculo);

            Servico servico = new Servico();
            servico.setNome("Troca de Oleo");
            servico.setDescricao("Troca completa de oleo do motor");
            servico.setPreco(150.00);
            servicoRepositorio.save(servico);
        }
    }
}
