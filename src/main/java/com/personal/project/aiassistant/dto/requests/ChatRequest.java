package com.personal.project.aiassistant.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(@NotBlank(message = "Message cannot be blank")
                              @Size(min = 1, max = 4000, message = "Message must be between 1 and 4000 characters")
                          String message) {
}
