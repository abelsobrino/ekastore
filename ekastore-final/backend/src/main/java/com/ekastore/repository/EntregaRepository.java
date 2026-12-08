
package com.ekastore.repository;

import com.ekastore.model.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EntregaRepository extends JpaRepository<Entrega, String> {

    Optional<Entrega> findByNroPedido(String nroPedido);

    boolean existsByNroPedido(String nroPedido);
}
