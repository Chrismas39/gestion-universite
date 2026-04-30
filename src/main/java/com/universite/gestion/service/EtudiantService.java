package com.universite.gestion.service;

import com.universite.gestion.entity.Etudiant;
import com.universite.gestion.repository.EtudiantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;

    public EtudiantService(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }

    public List<Etudiant> listerTous() {
        return etudiantRepository.findAll();
    }

    public Optional<Etudiant> trouverParId(Long id) {
        return etudiantRepository.findById(id);
    }

    @Transactional
    public void enregistrer(Etudiant etudiant) {
        validerUnicite(etudiant);
        etudiantRepository.save(etudiant);
    }

    @Transactional
    public void supprimer(Long id) {
        etudiantRepository.deleteById(id);
    }

    private void validerUnicite(Etudiant e) {
        Long id = e.getId();
        if (id == null) {
            if (etudiantRepository.existsByNumeroEtudiant(e.getNumeroEtudiant())) {
                throw new DonneeEnConflitException("Ce numéro étudiant est déjà utilisé.");
            }
            if (etudiantRepository.existsByEmail(e.getEmail())) {
                throw new DonneeEnConflitException("Cet e-mail est déjà utilisé.");
            }
        } else {
            if (etudiantRepository.existsByNumeroEtudiantAndIdNot(e.getNumeroEtudiant(), id)) {
                throw new DonneeEnConflitException("Ce numéro étudiant est déjà utilisé.");
            }
            if (etudiantRepository.existsByEmailAndIdNot(e.getEmail(), id)) {
                throw new DonneeEnConflitException("Cet e-mail est déjà utilisé.");
            }
        }
    }
}
