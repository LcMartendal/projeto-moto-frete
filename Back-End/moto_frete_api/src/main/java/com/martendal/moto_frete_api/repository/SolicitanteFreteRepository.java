package com.martendal.moto_frete_api.repository;

import com.martendal.moto_frete_api.entity.SolicitanteFrete;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SolicitanteFreteRepository extends JpaRepository<SolicitanteFrete, Long> {

    boolean existsByCpfOuCnpj(String cpfOuCnpj);

    boolean existsByUsuario_Id(Long usuarioId);

    Optional<SolicitanteFrete> findByUsuario_Id(Long usuarioId);
}
