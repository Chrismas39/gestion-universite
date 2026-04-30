package com.universite.gestion.repository;

import com.universite.gestion.entity.Enseignant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    boolean existsByMatricule(String matricule);

    boolean existsByEmail(String email);

    boolean existsByMatriculeAndIdNot(String matricule, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

    Optional<Enseignant> findByMatricule(String matricule);
}
