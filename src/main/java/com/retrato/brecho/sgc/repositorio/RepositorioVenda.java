package com.retrato.brecho.sgc.repositorio;

import com.retrato.brecho.sgc.dominio.entidade.Cliente;
import com.retrato.brecho.sgc.dominio.entidade.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RepositorioVenda extends JpaRepository<Venda, Long> {

    List<Venda> findByCliente(Cliente cliente);

    @Query("SELECT v FROM Venda v WHERE v.dataVenda BETWEEN :inicio AND :fim ORDER BY v.dataVenda DESC")
    List<Venda> findByPeriodo(@Param("inicio") LocalDateTime inicio,
                              @Param("fim") LocalDateTime fim);

    @Query("SELECT v FROM Venda v WHERE v.cliente.id = :clienteId ORDER BY v.dataVenda DESC")
    List<Venda> findByClienteId(@Param("clienteId") Long clienteId);

    @Query("SELECT COUNT(v) FROM Venda v WHERE v.cliente = :cliente")
    long countByCliente(@Param("cliente") Cliente cliente);

    /**
     * Retorna lista de [ano, total] agregando todas as vendas.
     * O ano e extraido via EXTRACT(YEAR FROM ...) (funcao JPQL padrao).
     */
    @Query("SELECT EXTRACT(YEAR FROM v.dataVenda) AS ano, SUM(v.valorTotal) AS total " +
           "FROM Venda v GROUP BY EXTRACT(YEAR FROM v.dataVenda) ORDER BY ano")
    List<Object[]> totalVendasPorAno();
}
