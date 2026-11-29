package com.pecacerta.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pecacerta.api.dto.FornecedorRequestDTO;
import com.pecacerta.api.dto.FornecedorResponseDTO;
import com.pecacerta.api.exception.ConflitoDadosException;
import com.pecacerta.api.exception.RecursoNaoEncontradoException;
import com.pecacerta.api.exception.RegraNegocioException;
import com.pecacerta.api.modell.Fornecedor;
import com.pecacerta.api.repository.FornecedorRepository;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository) {
        this.fornecedorRepository = fornecedorRepository;
    }

    @Transactional(readOnly = true)
    public List<FornecedorResponseDTO> listarTodos() {
        return fornecedorRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public FornecedorResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    @Transactional
    public FornecedorResponseDTO criar(FornecedorRequestDTO dto) {
        if (fornecedorRepository.existsByCnpj(dto.cnpj())) {
            throw new ConflitoDadosException("Já existe um fornecedor cadastrado com o CNPJ: " + dto.cnpj());
        }

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setRazaoSocial(dto.razaoSocial());
        fornecedor.setCnpj(dto.cnpj());
        fornecedor.setEmail(dto.email());
        fornecedor.setTelefone(dto.telefone());

        return toResponseDTO(fornecedorRepository.save(fornecedor));
    }

    @Transactional
    public FornecedorResponseDTO atualizar(Long id, FornecedorRequestDTO dto) {
        Fornecedor fornecedor = buscarEntidadePorId(id);

        if (!fornecedor.getCnpj().equals(dto.cnpj()) && fornecedorRepository.existsByCnpj(dto.cnpj())) {
            throw new ConflitoDadosException("Já existe outro fornecedor cadastrado com o CNPJ: " + dto.cnpj());
        }

        fornecedor.setRazaoSocial(dto.razaoSocial());
        fornecedor.setCnpj(dto.cnpj());
        fornecedor.setEmail(dto.email());
        fornecedor.setTelefone(dto.telefone());

        return toResponseDTO(fornecedorRepository.save(fornecedor));
    }

    @Transactional
    public void deletar(Long id) {
        Fornecedor fornecedor = buscarEntidadePorId(id);

        if (fornecedor.possuiProdutos()) {
            throw new RegraNegocioException("Não é possível excluir um fornecedor que possui produtos vinculados.");
        }

        fornecedorRepository.delete(fornecedor);
    }

    public Fornecedor buscarEntidadePorId(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado com ID: " + id));
    }

    private FornecedorResponseDTO toResponseDTO(Fornecedor fornecedor) {
        return new FornecedorResponseDTO(
                fornecedor.getId(),
                fornecedor.getRazaoSocial(),
                fornecedor.getCnpj(),
                fornecedor.getEmail(),
                fornecedor.getTelefone()
        );
    }
}