package ua.edu.duikt.logsage.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
        @NotBlank @Size(max=80) String name,
        @NotBlank @Size(max=40) String environment) { }
