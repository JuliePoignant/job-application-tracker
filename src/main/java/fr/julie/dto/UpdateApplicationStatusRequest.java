package fr.julie.dto;

import fr.julie.Status;
import jakarta.validation.constraints.NotNull;

public record UpdateApplicationStatusRequest(@NotNull Status status) {
}
