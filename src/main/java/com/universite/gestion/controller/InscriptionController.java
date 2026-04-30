package com.universite.gestion.controller;

import com.universite.gestion.entity.Inscription;
import com.universite.gestion.service.CoursService;
import com.universite.gestion.service.DonneeEnConflitException;
import com.universite.gestion.service.EtudiantService;
import com.universite.gestion.service.InscriptionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/inscriptions")
public class InscriptionController {

    private final InscriptionService inscriptionService;
    private final EtudiantService etudiantService;
    private final CoursService coursService;

    public InscriptionController(
            InscriptionService inscriptionService,
            EtudiantService etudiantService,
            CoursService coursService) {
        this.inscriptionService = inscriptionService;
        this.etudiantService = etudiantService;
        this.coursService = coursService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("inscriptions", inscriptionService.listerTous());
        return "inscriptions/liste";
    }

    @GetMapping("/nouvelle")
    public String formulaireCreation(Model model) {
        Inscription inscription = new Inscription();
        inscription.setDateInscription(LocalDate.now());
        model.addAttribute("inscription", inscription);
        model.addAttribute("etudiants", etudiantService.listerTous());
        model.addAttribute("coursList", coursService.listerTous());
        model.addAttribute("titreForm", "Nouvelle inscription");
        return "inscriptions/form";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return inscriptionService.trouverParId(id)
                .map(i -> {
                    model.addAttribute("inscription", i);
                    model.addAttribute("etudiants", etudiantService.listerTous());
                    model.addAttribute("coursList", coursService.listerTous());
                    model.addAttribute("etudiantIdSelection", i.getEtudiant().getId());
                    model.addAttribute("coursIdSelection", i.getCours().getId());
                    model.addAttribute("titreForm", "Inscription et note");
                    return "inscriptions/form";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("errorMessage", "Inscription introuvable.");
                    return "redirect:/inscriptions";
                });
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("inscription") Inscription inscription,
            BindingResult bindingResult,
            @RequestParam("etudiantId") Long etudiantId,
            @RequestParam("coursId") Long coursId,
            Model model) {
        model.addAttribute("etudiants", etudiantService.listerTous());
        model.addAttribute("coursList", coursService.listerTous());
        model.addAttribute("etudiantIdSelection", etudiantId);
        model.addAttribute("coursIdSelection", coursId);
        if (bindingResult.hasErrors()) {
            model.addAttribute("titreForm", inscription.getId() == null ? "Nouvelle inscription" : "Inscription et note");
            return "inscriptions/form";
        }
        try {
            inscriptionService.enregistrer(inscription, etudiantId, coursId);
        } catch (DonneeEnConflitException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("titreForm", inscription.getId() == null ? "Nouvelle inscription" : "Inscription et note");
            return "inscriptions/form";
        }
        return "redirect:/inscriptions";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        inscriptionService.supprimer(id);
        ra.addFlashAttribute("successMessage", "Inscription supprimée.");
        return "redirect:/inscriptions";
    }
}
