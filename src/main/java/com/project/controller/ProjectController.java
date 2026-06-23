package com.project.controller;

import com.project.model.Projekt;
import com.project.service.ProjektService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class ProjectController {

    private static final Logger logger = LoggerFactory.getLogger(ProjectController.class);

    private final ProjektService projektService;

    public ProjectController(ProjektService projektService) {
        this.projektService = projektService;
    }

    @GetMapping("/projektList")
    public String listProjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String nazwa,
            Model model) {
        logger.info("GET /projektList, page: {}, size: {}, nazwa: {}", page, size, nazwa);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "nazwa"));

        Page<Projekt> projekty;
        if (nazwa != null && !nazwa.isBlank()) {
            projekty = projektService.searchByNazwa(nazwa, pageable);
        } else {
            projekty = projektService.getProjekty(pageable);
        }

        model.addAttribute("projekty", projekty);
        model.addAttribute("nazwa", nazwa);
        return "projektList";
    }

    @GetMapping("/projektEdit")
    public String editProject(
            @RequestParam(required = false) Integer id,
            Model model) {
        logger.info("GET /projektEdit, id: {}", id);

        if (id != null) {
            Optional<Projekt> projekt = projektService.getProjekt(id);
            if (projekt.isPresent()) {
                model.addAttribute("projekt", projekt.get());
            } else {
                model.addAttribute("projekt", new Projekt());
            }
        } else {
            model.addAttribute("projekt", new Projekt());
        }
        return "projektEdit";
    }

    @PostMapping("/projektEdit")
    public String saveProject(
            @Valid @ModelAttribute Projekt projekt,
            BindingResult bindingResult,
            @RequestParam(required = false) String cancel,
            @RequestParam(required = false) String delete,
            Model model) {
        logger.info("POST /projektEdit, cancel: {}, delete: {}", cancel, delete);

        if (cancel != null) {
            return "redirect:/projektList";
        }

        if (delete != null && projekt.getProjektId() != null) {
            projektService.deleteProjekt(projekt.getProjektId());
            return "redirect:/projektList";
        }

        if (bindingResult.hasErrors()) {
            return "projektEdit";
        }

        projekt.setDataczasUtworzenia(null);
        projekt.setDataczasModyfikacji(null);
        projekt.setZadania(null);
        projekt.setStudenci(null);

        projektService.setProjekt(projekt);
        return "redirect:/projektList";
    }
}
