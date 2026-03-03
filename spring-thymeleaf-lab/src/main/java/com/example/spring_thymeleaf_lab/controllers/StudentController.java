package com.example.spring_thymeleaf_lab.controllers;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.spring_thymeleaf_lab.models.Student;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/students")
public class StudentController {

    // In-memory storage for students (in a real app, this would be a database)
    private List<Student> students = new ArrayList<>();
    private Long nextId = 1L;

    @GetMapping("/list")
    public String listStudents(@RequestParam(required = false) String search, Model model) {
        List<Student> filteredList = students;
        if (search != null && !search.isEmpty()) {
            filteredList = students.stream()
                .filter(s -> s.getName().toLowerCase().contains(search.toLowerCase())
                          || s.getMajor().toLowerCase().contains(search.toLowerCase()))
                .toList();
        }
        model.addAttribute("students", filteredList);
        return "students/list";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("student", new Student());
        return "students/register";
    }

    @PostMapping("/register")
    public String registerStudent(@Valid @ModelAttribute("student") Student student,
                                 BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "students/register";
        }

        if (student.getId() == null) {
        student.setId(nextId++);
        students.add(student);
    } else {
        // Update existing student logic
        int index = -1;
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equals(student.getId())) {
                index = i;
                break;
            }
        }
        if (index != -1) students.set(index, student);
    }
        return "redirect:/students/list";
    }

@GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id) {
        students.removeIf(s -> s.getId().equals(id));
        return "redirect:/students/list";
    }

@GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Student student = students.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id:" + id));
        model.addAttribute("student", student);
        return "students/register";
    }

}