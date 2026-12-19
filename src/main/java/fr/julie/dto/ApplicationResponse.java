package fr.julie.dto;

import fr.julie.RemoteMode;
import fr.julie.Status;

public record ApplicationResponse(long id, String companyName, String city, String position,
                                  Status status, int daysSinceApplication, String followUpMessage, RemoteMode remoteMode) {
}
