package com.universite.gestion.service;

import com.universite.gestion.entity.Cours;
import com.universite.gestion.entity.Enseignant;
import com.universite.gestion.repository.CoursRepository;
import com.universite.gestion.repository.EnseignantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CoursService {

    private final CoursRepository coursRepository;
    private final EnseignantRepository enseignantRepository;

    public CoursService(CoursRepository coursRepository, EnseignantRepository enseignantRepository) {
        this.coursRepository = coursRepository;
        this.enseignantRepository = enseignantRepository;
    }

    public List<Cours> listerTous() {
        return coursRepository.findAll();
    }

    public Optional<Cours> trouverParId(Long id) {
        return coursRepository.findById(id);
    }

    @Transactional
    public void enregistrer(Cours cours, Long enseignantId) {
        if (enseignantId != null) {
            Enseignant ens = enseignantRepository.findById(enseignantId)
                    .orElseThrow(() -> new DonneeEnConflitException("Enseignant introuvable."));
            cours.setEnseignant(ens);
        } else {
            cours.setEnseignant(null);
        }
        validerCode(cours);
        coursRepository.save(cours);
    }

    @Transactional
    public void supprimer(Long id) {
        coursRepository.deleteById(id);
    }

    private void validerCode(Cours c) {
        Long id = c.getId();
        if (id == null) {
            if (coursRepository.existsByCode(c.getCode())) {
                throw new DonneeEnConflitException("Ce code cours est déjà utilisé.");
            }
        } else {
            if (coursRepository.existsByCodeAndIdNot(c.getCode(), id)) {
                throw new DonneeEnConflitException("Ce code cours est déjà utilisé.");
            }
        }
    }
}
