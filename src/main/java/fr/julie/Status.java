package fr.julie;

public enum Status {
    SENT("Envoyée"),
    INTERVIEW("Entretien"),
    REJECTED("Refusée"),
    OFFER("Offre reçue");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
