package com.pecacerta.api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pecacerta.api.dto.ProdutoRequestDTO;
import com.pecacerta.api.dto.ProdutoResponseDTO;
import com.pecacerta.api.dto.VeiculoResponseDTO;
import com.pecacerta.api.exception.ConflitoDadosException;
import com.pecacerta.api.exception.RecursoNaoEncontradoException;
import com.pecacerta.api.exception.RegraNegocioException;
import com.pecacerta.api.modell.Categoria;
import com.pecacerta.api.modell.Fornecedor;
import com.pecacerta.api.modell.Produto;
import com.pecacerta.api.modell.Veiculo;
import com.pecacerta.api.repository.ProdutoRepository;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaService categoriaService;
    private final FornecedorService fornecedorService;
    private final VeiculoService veiculoService;

    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaService categoriaService,
            FornecedorService fornecedorService,
            VeiculoService veiculoService) {
        this.produtoRepository = produtoRepository;
        this.categoriaService = categoriaService;
        this.fornecedorService = fornecedorService;
        this.veiculoService = veiculoService;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarTodos() {
        return produtoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> buscarPorTermo(String termo) {
        return produtoRepository.findByNomeContainingIgnoreCaseOrCodigoContainingIgnoreCase(termo, termo)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarPorCategoria(Long categoriaId) {
        categoriaService.buscarEntidadePorId(categoriaId);
        return produtoRepository.findByCategoriaId(categoriaId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarPorVeiculo(Long veiculoId) {
        veiculoService.buscarEntidadePorId(veiculoId);
        return produtoRepository.findByVeiculosId(veiculoId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public ProdutoResponseDTO criar(ProdutoRequestDTO dto) {
        if (produtoRepository.existsByCodigoIgnoreCase(dto.codigo())) {
            throw new ConflitoDadosException("Já existe um produto cadastrado com o código: " + dto.codigo());
        }

        Categoria categoria = categoriaService.buscarEntidadePorId(dto.categoriaId());
        Fornecedor fornecedor = fornecedorService.buscarEntidadePorId(dto.fornecedorId());
        List<Veiculo> veiculos = resolverVeiculos(dto.veiculosIds());

        Produto produto = new Produto();
        produto.setCodigo(dto.codigo());
        produto.setNome(dto.nome());
        produto.setDescricao(dto.descricao());
        produto.setPreco(dto.preco());
        produto.setQuantidadeEstoque(dto.quantidadeEstoque());
        produto.setEstoqueMinimo(dto.estoqueMinimo());
        produto.setAtivo(dto.ativo() != null ? dto.ativo() : true);
        produto.setCategoria(categoria);
        produto.setFornecedor(fornecedor);
        produto.setVeiculos(veiculos);

        return toResponseDTO(produtoRepository.save(produto));
    }

    @Transactional
    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {
        Produto produto = buscarEntidadePorId(id);

        if (!produto.getCodigo().equalsIgnoreCase(dto.codigo())
                && produtoRepository.existsByCodigoIgnoreCase(dto.codigo())) {
            throw new ConflitoDadosException("Já existe outro produto cadastrado com o código: " + dto.codigo());
        }

        Categoria categoria = categoriaService.buscarEntidadePorId(dto.categoriaId());
        Fornecedor fornecedor = fornecedorService.buscarEntidadePorId(dto.fornecedorId());
        List<Veiculo> veiculos = resolverVeiculos(dto.veiculosIds());

        produto.setCodigo(dto.codigo());
        produto.setNome(dto.nome());
        produto.setDescricao(dto.descricao());
        produto.setPreco(dto.preco());
        produto.setQuantidadeEstoque(dto.quantidadeEstoque());
        produto.setEstoqueMinimo(dto.estoqueMinimo());
        if (dto.ativo() != null) {
            produto.setAtivo(dto.ativo());
        }
        produto.setCategoria(categoria);
        produto.setFornecedor(fornecedor);
        produto.setVeiculos(veiculos);

        return toResponseDTO(produtoRepository.save(produto));
    }

    @Transactional
    public ProdutoResponseDTO reporEstoque(Long id, Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new RegraNegocioException("A quantidade para reposição deve ser maior que zero.");
        }

        Produto produto = buscarEntidadePorId(id);
        produto.reporEstoque(quantidade);
        return toResponseDTO(produtoRepository.save(produto));
    }

    @Transactional
    public void deletar(Long id) {
        Produto produto = buscarEntidadePorId(id);
        produtoRepository.delete(produto);
    }

    public Produto buscarEntidadePorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado com ID: " + id));
    }

    private List<Veiculo> resolverVeiculos(List<Long> veiculosIds) {
        if (veiculosIds == null || veiculosIds.isEmpty()) {
            return new ArrayList<>();
        }
        return veiculosIds.stream()
                .distinct()
                .map(veiculoService::buscarEntidadePorId)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private ProdutoResponseDTO toResponseDTO(Produto produto) {
        List<VeiculoResponseDTO> veiculosDTO = produto.getVeiculos() == null
                ? List.of()
                : produto.getVeiculos().stream()
                        .map(v -> new VeiculoResponseDTO(
                                v.getId(),
                                v.getMarca(),
                                v.getModelo(),
                                v.getAnoInicial(),
                                v.getAnoFinal()))
                        .toList();

        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getCodigo(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco(),
                produto.getQuantidadeEstoque(),
                produto.getEstoqueMinimo(),
                produto.getAtivo(),
                produto.abaixoDoMinimo(),
                produto.getCategoria().getId(),
                produto.getCategoria().getNome(),
                produto.getFornecedor().getId(),
                produto.getFornecedor().getRazaoSocial(),
                veiculosDTO
        );
    }
}