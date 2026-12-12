package fr.julie;

public class ApplicationTracker {

    public static void main(String[] args) {
        Company company1 = new Company("Entreprise 1", "Nantes", false);
        Company company2 = new Company("Entreprise 2", "France", true);
        Company company3 = new Company("Entreprise 3", "US", true);

        Application[] applications = {
                new Application(company1, "Développeur React junior", Status.SENT, 3),
                new Application(company2, "Fullstack developer", Status.SENT, 1),
                new Application(company1, "Junior JavaScript Developer", Status.REJECTED, 15),
                new Application(company3, "Développeur junior", Status.REJECTED, 6),
                new Application(company2, "Java / React developer", Status.SENT, 20),
                new Application(company3, "Développeur fullstack junior", Status.INTERVIEW, 7),
                new Application(company1, "Junior fullstack developer", Status.SENT, 14)
        };

        int urgentCount = 0;
        int responseCount = 0;

        for (int i = 0; i < applications.length; i++) {
            System.out.println(i + 1 + ". " + applications[i]);
            if (applications[i].isUrgent()) {
                urgentCount++;
            }
            if (applications[i].getStatus() != Status.SENT) {
                responseCount++;
            }
        }

        System.out.println("Relances urgentes : " + urgentCount);
        System.out.println("Nombre de réponses reçues : " + responseCount + " sur " + applications.length + " candidatures");


        for (Status status : Status.values()) {
            System.out.println(status.getLabel());
        }

        // return an IllegalArgumentException error
        // System.out.println(Status.valueOf("INTERVEW"));

        Summarizable[] summarizables = {applications[0], company1, applications[3], company2, applications[4], company3};
        for (Summarizable item : summarizables) {
            System.out.println(item.summary());
        }

        Reminder[] reminders = {
                new EmailReminder(applications[0]),
                new ConsoleReminder(applications[1])
        };

        for (Reminder reminder : reminders) {
            reminder.print();
        }
    }
}
