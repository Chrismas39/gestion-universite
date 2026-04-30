package com.universite.gestion.controller;

import com.universite.gestion.entity.Cours;
import com.universite.gestion.service.CoursService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cours")
public class CoursController {

    private final CoursService coursService;
    private final EnseignantService enseignantService;

    public CoursController(CoursService coursService, EnseignantService enseignantService) {
        this.coursService = coursService;
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("coursList", coursService.listerTous());
        return "cours/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        Cours cours = new Cours();
        cours.setCredits(3);
        model.addAttribute("cours", cours);
        model.addAttribute("enseignants", enseignantService.listerTous());
        model.addAttribute("titreForm", "Nouveau cours");
        return "cours/form";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return coursService.trouverParId(id)
                .map(c -> {
                    model.addAttribute("cours", c);
                    model.addAttribute("enseignants", enseignantService.listerTous());
                    model.addAttribute(
                            "enseignantIdSelection",
                            c.getEnseignant() != null ? c.getEnseignant().getId() : null);
                    model.addAttribute("titreForm", "Modifier le cours");
                    return "cours/form";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("errorMessage", "Cours introuvable.");
                    return "redirect:/cours";
                });
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("cours") Cours cours,
            BindingResult bindingResult,
            @RequestParam(value = "enseignantId", required = false) Long enseignantId,
            Model model) {
        model.addAttribute("enseignants", enseignantService.listerTous());
        model.addAttribute("enseignantIdSelection", enseignantId);
        if (bindingResult.hasErrors()) {
            model.addAttribute("titreForm", cours.getId() == null ? "Nouveau cours" : "Modifier le cours");
            return "cours/form";
        }
        try {
            coursService.enregistrer(cours, enseignantId);
        } catch (DonneeEnConflitException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("titreForm", cours.getId() == null ? "Nouveau cours" : "Modifier le cours");
            return "cours/form";
        }
        return "redirect:/cours";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            coursService.supprimer(id);
            ra.addFlashAttribute("successMessage", "Cours supprimé.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", "Impossible de supprimer (inscriptions existantes).");
        }
        return "redirect:/cours";
    }
}
