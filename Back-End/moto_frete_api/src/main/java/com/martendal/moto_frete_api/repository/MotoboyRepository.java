package com.martendal.moto_frete_api.repository;

import com.martendal.moto_frete_api.entity.Motoboy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MotoboyRepository extends JpaRepository<Motoboy, Long> {

    Page<Motoboy> findAll(Pageable pageable);

    boolean existsByUsuario_Id(Long usuarioId);

    Optional<Motoboy> findByUsuario_Id(Long usuarioId);

    boolean existsByCpf(String cpf);

}
