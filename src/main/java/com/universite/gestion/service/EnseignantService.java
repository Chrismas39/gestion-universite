package com.universite.gestion.service;

import com.universite.gestion.entity.Enseignant;
import com.universite.gestion.repository.EnseignantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EnseignantService {

    private final EnseignantRepository enseignantRepository;

    public EnseignantService(EnseignantRepository enseignantRepository) {
        this.enseignantRepository = enseignantRepository;
    }

    public List<Enseignant> listerTous() {
        return enseignantRepository.findAll();
    }

    public Optional<Enseignant> trouverParId(Long id) {
        return enseignantRepository.findById(id);
    }

    @Transactional
    public void enregistrer(Enseignant enseignant) {
        validerUnicite(enseignant);
        enseignantRepository.save(enseignant);
    }

    @Transactional
    public void supprimer(Long id) {
        enseignantRepository.deleteById(id);
    }

    private void validerUnicite(Enseignant e) {
        Long id = e.getId();
        if (id == null) {
            if (enseignantRepository.existsByMatricule(e.getMatricule())) {
                throw new DonneeEnConflitException("Ce matricule est déjà utilisé.");
            }
            if (enseignantRepository.existsByEmail(e.getEmail())) {
                throw new DonneeEnConflitException("Cet e-mail est déjà utilisé.");
            }
        } else {
            if (enseignantRepository.existsByMatriculeAndIdNot(e.getMatricule(), id)) {
                throw new DonneeEnConflitException("Ce matricule est déjà utilisé.");
            }
            if (enseignantRepository.existsByEmailAndIdNot(e.getEmail(), id)) {
                throw new DonneeEnConflitException("Cet e-mail est déjà utilisé.");
            }
        }
    }
}
