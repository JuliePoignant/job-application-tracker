package fr.julie.dto;

import fr.julie.RemoteMode;
import fr.julie.Status;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateApplicationRequest(@NotBlank String companyName, @NotBlank String city,
                                       @NotBlank String position, @NotNull Status status,
                                       @Min(0) int daysSinceApplication,
                                       @NotNull RemoteMode remoteMode) {
}