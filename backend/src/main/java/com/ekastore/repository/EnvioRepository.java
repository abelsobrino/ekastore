
package com.ekastore.repository;

import com.ekastore.model.Envio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EnvioRepository extends JpaRepository<Envio, String> {

    Optional<Envio> findByNroPedido(String nroPedido);

    boolean existsByNroPedido(String nroPedido);
}
