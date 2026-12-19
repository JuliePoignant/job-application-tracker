package fr.julie;

public enum RemoteMode {
    NONE("Aucun"),
    PARTIAL("Partiel"),
    FULL("Full remote");

    private final String label;

    RemoteMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
