package com.example.AI.Resume.Analyzer;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/roles")
@CrossOrigin(origins = "*")
public class RoleController {

    @GetMapping
    public List<String> getAvailableRoles() {
        return Arrays.asList(
            "Software Engineer", 
            "Backend Developer", 
            "Frontend Developer",
            "Full Stack Developer", 
            "Data Analyst", 
            "Data Scientist",
            "Machine Learning Engineer", 
            "AI Engineer", 
            "Prompt Engineer",
            "Cloud Architect", 
            "Cloud Engineer", 
            "DevOps Engineer",
            "Technology Consultant", 
            "Solutions Architect", 
            "Product Manager",
            "Cybersecurity Analyst"
        );
    }
}