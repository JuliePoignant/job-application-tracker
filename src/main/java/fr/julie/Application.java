package fr.julie;

public class Application implements Summarizable {
    private static final int FOLLOW_UP_THRESHOLD_DAYS = 7;
    private static final int URGENT_THRESHOLD_DAYS = 14;

    private final Company company;
    private final String position;
    private Status status;
    private int daysSinceApplication;

    public Application(Company company, String position, Status status, int daysSinceApplication) {
        this.company = company;
        this.position = position;
        this.status = status;
        this.daysSinceApplication = daysSinceApplication;
    }

    public Company getCompany() {
        return company;
    }

    public String getPosition() {
        return position;
    }

    public Status getStatus() {
        return status;
    }

    public int getDaysSinceApplication() {
        return daysSinceApplication;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String followUpMessage() {
        String message;

        if (status != Status.SENT) {
            message = "Réponse déjà reçue";
        } else if (daysSinceApplication < 0) {
            message = "Date invalide";
        } else if (daysSinceApplication < FOLLOW_UP_THRESHOLD_DAYS) {
            message = "Pas encore";
        } else if (daysSinceApplication <= URGENT_THRESHOLD_DAYS) {
            message = "A relancer";
        } else {
            message = "Relance urgente";
        }

        return message;
    }

    public boolean isUrgent() {
        return status == Status.SENT && daysSinceApplication > URGENT_THRESHOLD_DAYS;
    }

    @Override
    public String toString() {
        return (company.name() + " - " + position + " - " + status.getLabel() + " - il y a " + daysSinceApplication + " jours(s) - " + followUpMessage());
    }

    @Override
    public String summary() {
        return company.name() + " - " + position + " - (" + status.getLabel().toLowerCase() + ")";
    }
}
