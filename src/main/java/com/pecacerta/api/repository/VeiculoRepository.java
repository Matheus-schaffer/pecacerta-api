package com.pecacerta.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pecacerta.api.modell.Veiculo;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    boolean existsByMarcaIgnoreCaseAndModeloIgnoreCaseAndAnoInicialAndAnoFinal(
            String marca, String modelo, Integer anoInicial, Integer anoFinal);
}