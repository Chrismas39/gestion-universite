package com.universite.gestion.service;

import com.universite.gestion.entity.Cours;
import com.universite.gestion.entity.Etudiant;
import com.universite.gestion.entity.Inscription;
import com.universite.gestion.repository.CoursRepository;
import com.universite.gestion.repository.EtudiantRepository;
import com.universite.gestion.repository.InscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;
    private final EtudiantRepository etudiantRepository;
    private final CoursRepository coursRepository;

    public InscriptionService(
            InscriptionRepository inscriptionRepository,
            EtudiantRepository etudiantRepository,
            CoursRepository coursRepository) {
        this.inscriptionRepository = inscriptionRepository;
        this.etudiantRepository = etudiantRepository;
        this.coursRepository = coursRepository;
    }

    public List<Inscription> listerTous() {
        return inscriptionRepository.findAll();
    }

    public Optional<Inscription> trouverParId(Long id) {
        return inscriptionRepository.findById(id);
    }

    @Transactional
    public void enregistrer(Inscription inscription, Long etudiantId, Long coursId) {
        Etudiant etu = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new DonneeEnConflitException("Étudiant introuvable."));
        Cours cours = coursRepository.findById(coursId)
                .orElseThrow(() -> new DonneeEnConflitException("Cours introuvable."));
        inscription.setEtudiant(etu);
        inscription.setCours(cours);

        Long id = inscription.getId();
        if (id == null) {
            if (inscriptionRepository.existsByEtudiantIdAndCoursId(etudiantId, coursId)) {
                throw new DonneeEnConflitException("Cet étudiant est déjà inscrit à ce cours.");
            }
        } else {
            if (inscriptionRepository.existsByEtudiantIdAndCoursIdAndIdNot(etudiantId, coursId, id)) {
                throw new DonneeEnConflitException("Cet étudiant est déjà inscrit à ce cours.");
            }
        }
        inscriptionRepository.save(inscription);
    }

    @Transactional
    public void supprimer(Long id) {
        inscriptionRepository.deleteById(id);
    }
}
