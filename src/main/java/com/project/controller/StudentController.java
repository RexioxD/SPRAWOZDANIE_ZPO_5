package com.project.controller;

import com.project.model.Student;
import com.project.service.StudentService;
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
public class StudentController {

    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/studentList")
    public String listStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String nazwisko,
            Model model) {
        logger.info("GET /studentList, page: {}, size: {}, nazwisko: {}", page, size, nazwisko);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "nazwisko"));

        Page<Student> studenci;
        if (nazwisko != null && !nazwisko.isBlank()) {
            java.util.List<Student> lista = studentService.getStudenciByNazwisko(nazwisko);
            model.addAttribute("studenciList", lista);
            model.addAttribute("nazwisko", nazwisko);
            model.addAttribute("pageMode", "list");
            return "studentList";
        } else {
            studenci = studentService.getStudenci(pageable);
        }

        model.addAttribute("studenci", studenci);
        model.addAttribute("nazwisko", nazwisko);
        return "studentList";
    }

    @GetMapping("/studentEdit")
    public String editStudent(
            @RequestParam(required = false) Integer id,
            Model model) {
        logger.info("GET /studentEdit, id: {}", id);

        if (id != null) {
            Optional<Student> student = studentService.getStudent(id);
            if (student.isPresent()) {
                model.addAttribute("student", student.get());
            } else {
                model.addAttribute("student", new Student());
            }
        } else {
            model.addAttribute("student", new Student());
        }
        return "studentEdit";
    }

    @PostMapping("/studentEdit")
    public String saveStudent(
            @Valid @ModelAttribute Student student,
            BindingResult bindingResult,
            @RequestParam(required = false) String cancel,
            @RequestParam(required = false) String delete,
            Model model) {
        logger.info("POST /studentEdit, cancel: {}, delete: {}", cancel, delete);

        if (cancel != null) {
            return "redirect:/studentList";
        }

        if (delete != null && student.getStudentId() != null) {
            studentService.deleteStudent(student.getStudentId());
            return "redirect:/studentList";
        }

        if (bindingResult.hasErrors()) {
            return "studentEdit";
        }

        student.setProjekty(null);

        studentService.setStudent(student);
        return "redirect:/studentList";
    }
}
