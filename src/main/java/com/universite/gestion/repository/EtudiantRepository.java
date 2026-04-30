package com.universite.gestion.repository;

import com.universite.gestion.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByNumeroEtudiant(String numeroEtudiant);

    boolean existsByEmail(String email);

    boolean existsByNumeroEtudiantAndIdNot(String numeroEtudiant, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

    Optional<Etudiant> findByNumeroEtudiant(String numeroEtudiant);

    Optional<Etudiant> findByEmail(String email);
}
