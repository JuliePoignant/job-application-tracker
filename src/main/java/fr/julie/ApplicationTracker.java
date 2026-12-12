package fr.julie;

public class ApplicationTracker {

    public static void main(String[] args) {
        Company company1 = new Company("Entreprise 1", "Nantes", false);
        Company company2 = new Company("Entreprise 2", "France", true);
        Company company3 = new Company("Entreprise 3", "US", true);

        Application[] applications = {
                new Application(company1, "Développeur React junior", "SENT", 3),
                new Application(company2, "Fullstack developer", "SENT", 1),
                new Application(company1, "Junior JavaScript Developer", "REJECTED", 15),
                new Application(company3, "Développeur junior", "REJECTED", 6),
                new Application(company2, "Java / React developer", "SENT", 20),
                new Application(company3, "Développeur fullstack junior", "INTERVIEW", 7),
                new Application(company1, "Junior fullstack developer", "SENT", 14)
        };

        int urgentCount = 0;
        int responseCount = 0;

        for (int i = 0; i < applications.length; i++) {
            System.out.println(i + ". " + applications[i]);
            if (applications[i].isUrgent()) {
                urgentCount++;
            }
            if (!applications[i].getStatus().equals("SENT")) {
                responseCount++;
            }
        }

        System.out.println("Relances urgentes : " + urgentCount);
        System.out.println("Nombre de réponses reçues : " + responseCount + " sur " + applications.length + " candidatures");
    }
}
