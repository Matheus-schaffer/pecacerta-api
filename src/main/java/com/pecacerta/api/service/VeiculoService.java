package com.pecacerta.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pecacerta.api.dto.VeiculoRequestDTO;
import com.pecacerta.api.dto.VeiculoResponseDTO;
import com.pecacerta.api.exception.ConflitoDadosException;
import com.pecacerta.api.exception.RecursoNaoEncontradoException;
import com.pecacerta.api.exception.RegraNegocioException;
import com.pecacerta.api.modell.Veiculo;
import com.pecacerta.api.repository.VeiculoRepository;

@Service
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;

    public VeiculoService(VeiculoRepository veiculoRepository) {
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponseDTO> listarTodos() {
        return veiculoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public VeiculoResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    @Transactional
    public VeiculoResponseDTO criar(VeiculoRequestDTO dto) {
        validarIntervaloAnos(dto.anoInicial(), dto.anoFinal());

        if (veiculoRepository.existsByMarcaIgnoreCaseAndModeloIgnoreCaseAndAnoInicialAndAnoFinal(
                dto.marca(), dto.modelo(), dto.anoInicial(), dto.anoFinal())) {
            throw new ConflitoDadosException("Este veículo com a mesma faixa de anos já está cadastrado.");
        }

        Veiculo veiculo = new Veiculo();
        veiculo.setMarca(dto.marca());
        veiculo.setModelo(dto.modelo());
        veiculo.setAnoInicial(dto.anoInicial());
        veiculo.setAnoFinal(dto.anoFinal());

        return toResponseDTO(veiculoRepository.save(veiculo));
    }

    @Transactional
    public VeiculoResponseDTO atualizar(Long id, VeiculoRequestDTO dto) {
        validarIntervaloAnos(dto.anoInicial(), dto.anoFinal());

        Veiculo veiculo = buscarEntidadePorId(id);

        boolean mudouDados = !veiculo.getMarca().equalsIgnoreCase(dto.marca())
                || !veiculo.getModelo().equalsIgnoreCase(dto.modelo())
                || !veiculo.getAnoInicial().equals(dto.anoInicial())
                || !veiculo.getAnoFinal().equals(dto.anoFinal());

        if (mudouDados && veiculoRepository.existsByMarcaIgnoreCaseAndModeloIgnoreCaseAndAnoInicialAndAnoFinal(
                dto.marca(), dto.modelo(), dto.anoInicial(), dto.anoFinal())) {
            throw new ConflitoDadosException("Já existe outro veículo cadastrado com esses mesmos dados.");
        }

        veiculo.setMarca(dto.marca());
        veiculo.setModelo(dto.modelo());
        veiculo.setAnoInicial(dto.anoInicial());
        veiculo.setAnoFinal(dto.anoFinal());

        return toResponseDTO(veiculoRepository.save(veiculo));
    }

    @Transactional
    public void deletar(Long id) {
        Veiculo veiculo = buscarEntidadePorId(id);
        veiculoRepository.delete(veiculo);
    }

    public Veiculo buscarEntidadePorId(Long id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado com ID: " + id));
    }

    private void validarIntervaloAnos(Integer anoInicial, Integer anoFinal) {
        if (anoInicial > anoFinal) {
            throw new RegraNegocioException("O ano inicial (" + anoInicial + ") não pode ser maior que o ano final (" + anoFinal + ").");
        }
    }

    private VeiculoResponseDTO toResponseDTO(Veiculo veiculo) {
        return new VeiculoResponseDTO(
                veiculo.getId(),
                veiculo.getMarca(),
                veiculo.getModelo(),
                veiculo.getAnoInicial(),
                veiculo.getAnoFinal()
        );
    }
}