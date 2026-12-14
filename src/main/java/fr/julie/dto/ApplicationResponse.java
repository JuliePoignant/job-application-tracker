package fr.julie.dto;

import fr.julie.Status;

public record ApplicationResponse(long id, String companyName, String city, boolean remote, String position,
                                  Status status, int daysSinceApplication, String followUpMessage) {
}
