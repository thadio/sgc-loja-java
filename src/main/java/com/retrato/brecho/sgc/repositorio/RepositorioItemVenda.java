package com.retrato.brecho.sgc.repositorio;

import com.retrato.brecho.sgc.dominio.entidade.ItemVenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositorioItemVenda extends JpaRepository<ItemVenda, Long> {
}
