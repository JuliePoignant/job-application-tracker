package fr.julie;

public class ConsoleTracker {

    public static void main(String[] args) {
        String[] companies = {"NEXTEP-IT", "TalentTekPro", "Nexorlio", "XWiki", "Sopra Steria"};
        String[] positions = {"Développeur fullstack junior", "Développeur fullstack junior", "Développeur fullstack junior", "Développeur frontend junior", "Développeur fullstack junior"};
        String[] statuses = {"SENT", "REJECTED", "SENT", "INTERVIEW", "OFFER"};
        int[] daysSinceApplication = {2, 0, 21, 7, 20};

        int urgentCount = 0;

        for (int i = 0; i < companies.length; i++) {
            String message;
            if (!statuses[i].equals("SENT")) {
                message = "Réponse déjà reçue";
            } else if (daysSinceApplication[i] < 0) {
                message = "Date invalide";
            } else if (daysSinceApplication[i] < 7) {
                message = "Pas encore";
            } else if (daysSinceApplication[i] <= 14) {
                message = "A relancer";
            } else {
                message = "Relance urgente";
                urgentCount++;
            }

            System.out.println(i + 1 + ". " + companies[i] + " - " + positions[i] + " - " + statuses[i] + " - " + "il y a " + daysSinceApplication[i] + " jours(s)" + " - " + message);
        }

        System.out.println("Candidatures à relancer en urgence : " + urgentCount);
    }
}
