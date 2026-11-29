package com.pecacerta.api.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import com.pecacerta.api.model.enums.Perfil;
import com.pecacerta.api.modell.Categoria;
import com.pecacerta.api.modell.Cliente;
import com.pecacerta.api.modell.Fornecedor;
import com.pecacerta.api.modell.Produto;
import com.pecacerta.api.modell.Usuario;
import com.pecacerta.api.modell.Veiculo;
import com.pecacerta.api.repository.CategoriaRepository;
import com.pecacerta.api.repository.ClienteRepository;
import com.pecacerta.api.repository.FornecedorRepository;
import com.pecacerta.api.repository.ProdutoRepository;
import com.pecacerta.api.repository.UsuarioRepository;
import com.pecacerta.api.repository.VeiculoRepository;

@Configuration
public class DataLoader implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final FornecedorRepository fornecedorRepository;
    private final VeiculoRepository veiculoRepository;
    private final ProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;

    public DataLoader(
            CategoriaRepository categoriaRepository,
            FornecedorRepository fornecedorRepository,
            VeiculoRepository veiculoRepository,
            ProdutoRepository produtoRepository,
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository) {
        this.categoriaRepository = categoriaRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.veiculoRepository = veiculoRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() > 0) {
            return;
        }

        Categoria freios = new Categoria();
        freios.setNome("Freios");
        freios.setDescricao("Pastilhas, discos, lonas e fluidos de freio");

        Categoria suspensao = new Categoria();
        suspensao.setNome("Suspensão");
        suspensao.setDescricao("Amortecedores, molas, pivôs e bandejas");

        categoriaRepository.saveAll(List.of(freios, suspensao));

        Fornecedor bosch = new Fornecedor();
        bosch.setRazaoSocial("Robert Bosch Ltda");
        bosch.setCnpj("45990181000189");
        bosch.setEmail("vendas@bosch.com.br");
        bosch.setTelefone("1133445566");

        Fornecedor cofap = new Fornecedor();
        cofap.setRazaoSocial("Cofap Companhia Fabricadora de Peças");
        cofap.setCnpj("61079117000105");
        cofap.setEmail("contato@cofap.com.br");
        cofap.setTelefone("1144556677");

        fornecedorRepository.saveAll(List.of(bosch, cofap));

        Veiculo clio = new Veiculo();
        clio.setMarca("Renault");
        clio.setModelo("Clio 1.0 16V");
        clio.setAnoInicial(2005);
        clio.setAnoFinal(2012);

        Veiculo gol = new Veiculo();
        gol.setMarca("Volkswagen");
        gol.setModelo("Gol G5 1.0");
        gol.setAnoInicial(2008);
        gol.setAnoFinal(2013);

        veiculoRepository.saveAll(List.of(clio, gol));

        Produto pastilha = new Produto();
        pastilha.setCodigo("BOS-0986BB0123");
        pastilha.setNome("Jogo de Pastilhas de Freio Dianteira");
        pastilha.setDescricao("Pastilha de freio dianteira semimetálica");
        pastilha.setPreco(new BigDecimal("119.90"));
        pastilha.setQuantidadeEstoque(25);
        pastilha.setEstoqueMinimo(5);
        pastilha.setAtivo(true);
        pastilha.setCategoria(freios);
        pastilha.setFornecedor(bosch);
        pastilha.setVeiculos(List.of(clio, gol));

        Produto amortecedor = new Produto();
        amortecedor.setCodigo("COF-GP30115");
        amortecedor.setNome("Amortecedor Dianteiro Turbogás");
        amortecedor.setDescricao("Amortecedor estrutural dianteiro");
        amortecedor.setPreco(new BigDecimal("289.50"));
        amortecedor.setQuantidadeEstoque(12);
        amortecedor.setEstoqueMinimo(4);
        amortecedor.setAtivo(true);
        amortecedor.setCategoria(suspensao);
        amortecedor.setFornecedor(cofap);
        amortecedor.setVeiculos(List.of(clio));

        produtoRepository.saveAll(List.of(pastilha, amortecedor));

        Usuario admin = new Usuario();
        admin.setEmail("admin@pecacerta.com.br");
        admin.setSenha("123456");
        admin.setPerfil(Perfil.ADMIN);
        admin.setAtivo(true);

        Usuario userCliente = new Usuario();
        userCliente.setEmail("carlos.mecanica@email.com");
        userCliente.setSenha("123456");
        userCliente.setPerfil(Perfil.CLIENTE);
        userCliente.setAtivo(true);

        usuarioRepository.saveAll(List.of(admin, userCliente));

        Cliente cliente = new Cliente();
        cliente.setNome("Carlos Auto Mecânica");
        cliente.setCpf("12345678901");
        cliente.setEmail("carlos.mecanica@email.com");
        cliente.setTelefone("47999887766");
        cliente.setEndereco("Rua Walter Marquardt, 450 - Jaraguá do Sul");
        cliente.setUsuario(userCliente);

        clienteRepository.save(cliente);
    }
}