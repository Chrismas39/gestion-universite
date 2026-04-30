package com.universite.gestion.repository;

import com.universite.gestion.entity.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    boolean existsByEtudiantIdAndCoursIdAndIdNot(Long etudiantId, Long coursId, Long id);

    boolean existsByEtudiantIdAndCoursId(Long etudiantId, Long coursId);
}
