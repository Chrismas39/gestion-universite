package com.universite.gestion.controller;

import com.universite.gestion.entity.Etudiant;
import com.universite.gestion.service.DonneeEnConflitException;
import com.universite.gestion.service.EtudiantService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/etudiants")
public class EtudiantController {

    private final EtudiantService etudiantService;

    public EtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("etudiants", etudiantService.listerTous());
        return "etudiants/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        model.addAttribute("titreForm", "Nouvel étudiant");
        return "etudiants/form";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return etudiantService.trouverParId(id)
                .map(e -> {
                    model.addAttribute("etudiant", e);
                    model.addAttribute("titreForm", "Modifier l'étudiant");
                    return "etudiants/form";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("errorMessage", "Étudiant introuvable.");
                    return "redirect:/etudiants";
                });
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("etudiant") Etudiant etudiant,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("titreForm", etudiant.getId() == null ? "Nouvel étudiant" : "Modifier l'étudiant");
            return "etudiants/form";
        }
        try {
            etudiantService.enregistrer(etudiant);
        } catch (DonneeEnConflitException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("titreForm", etudiant.getId() == null ? "Nouvel étudiant" : "Modifier l'étudiant");
            return "etudiants/form";
        }
        return "redirect:/etudiants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            etudiantService.supprimer(id);
            ra.addFlashAttribute("successMessage", "Étudiant supprimé.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", "Impossible de supprimer (données liées).");
        }
        return "redirect:/etudiants";
    }
}
