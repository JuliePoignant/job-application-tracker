package fr.julie;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "applications")
public class Application implements Summarizable {
    private static final int FOLLOW_UP_THRESHOLD_DAYS = 7;
    private static final int URGENT_THRESHOLD_DAYS = 14;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(name = "days_since_application", nullable = false)
    private int daysSinceApplication;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RemoteMode remoteMode;

    protected Application() {
    }

    public Application(Company company, String position, Status status, int daysSinceApplication, RemoteMode remoteMode) {
        if (daysSinceApplication < 0) {
            throw new IllegalArgumentException("Nombre de jours invalide");
        }
        this.company = Objects.requireNonNull(company, "Veuillez choisir une entreprise");
        this.position = Objects.requireNonNull(position, "Le nom du poste ne peut pas être null");
        this.status = Objects.requireNonNull(status, "Le statut ne peut pas être null");
        this.daysSinceApplication = daysSinceApplication;
        this.remoteMode = Objects.requireNonNull(remoteMode);
    }

    public Long getId() {
        return id;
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

    public void setStatus(Status status) {
        this.status = status;
    }

    public int getDaysSinceApplication() {
        return daysSinceApplication;
    }

    public RemoteMode getRemoteMode() {
        return remoteMode;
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
        return company.name() + " - " + position + " - (" + status.getLabel()
                .toLowerCase() + ")";
    }
}
