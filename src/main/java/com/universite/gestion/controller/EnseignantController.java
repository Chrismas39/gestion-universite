package com.universite.gestion.controller;

import com.universite.gestion.entity.Enseignant;
import com.universite.gestion.service.DonneeEnConflitException;
import com.universite.gestion.service.EnseignantService;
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
@RequestMapping("/enseignants")
public class EnseignantController {

    private final EnseignantService enseignantService;

    public EnseignantController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("enseignants", enseignantService.listerTous());
        return "enseignants/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("enseignant", new Enseignant());
        model.addAttribute("titreForm", "Nouvel enseignant");
        return "enseignants/form";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return enseignantService.trouverParId(id)
                .map(e -> {
                    model.addAttribute("enseignant", e);
                    model.addAttribute("titreForm", "Modifier l'enseignant");
                    return "enseignants/form";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("errorMessage", "Enseignant introuvable.");
                    return "redirect:/enseignants";
                });
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("enseignant") Enseignant enseignant,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("titreForm", enseignant.getId() == null ? "Nouvel enseignant" : "Modifier l'enseignant");
            return "enseignants/form";
        }
        try {
            enseignantService.enregistrer(enseignant);
        } catch (DonneeEnConflitException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("titreForm", enseignant.getId() == null ? "Nouvel enseignant" : "Modifier l'enseignant");
            return "enseignants/form";
        }
        return "redirect:/enseignants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            enseignantService.supprimer(id);
            ra.addFlashAttribute("successMessage", "Enseignant supprimé.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", "Impossible de supprimer (cours ou données liées).");
        }
        return "redirect:/enseignants";
    }
}
