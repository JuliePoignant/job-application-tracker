package fr.julie;

public class FollowUpRules {

    public static void main(String[] args) {
        int daysSinceApplication = -3;

        String status = "INTERVIEW";
        String message = switch (status) {
            case "SENT" -> "Candidature envoyée";
            case "INTERVIEW" -> "Entretien planifié";
            case "REJECTED" -> "Candidature rejetée";
            case "OFFER" -> "Offre reçue";
            default -> "Statut inconnu";
        };

        if (daysSinceApplication < 0) {
            System.out.println("Date invalide");
        } else if (daysSinceApplication < 7) {
            System.out.println("Pas encore");
        } else if (daysSinceApplication <= 14) {
            System.out.println("A relancer");
        } else {
            System.out.println("Relance urgente");
        }

        System.out.println(message);
    }
}
