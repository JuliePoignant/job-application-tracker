package fr.julie;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import java.util.Comparator;
import java.util.stream.Collectors;

public class ApplicationTracker {

    static void main(String[] args) {
        Company company1 = new Company("Entreprise 1", "Nantes");
        Company company2 = new Company("Entreprise 2", "France");
        Company company3 = new Company("Entreprise 3", "US");

        // Exercice 1 : from array to list

        List<Application> applications = new ArrayList<>();
        applications.add(new Application(company1, "Développeur React junior", Status.SENT, 3, RemoteMode.FULL));
        applications.add(new Application(company2, "Fullstack developer", Status.SENT, 1, RemoteMode.PARTIAL));
        applications.add(new Application(company1, "Junior JavaScript Developer", Status.REJECTED, 15, RemoteMode.FULL));
        applications.add(new Application(company3, "Développeur junior", Status.REJECTED, 6, RemoteMode.NONE));
        applications.add(new Application(company2, "Java / React developer", Status.SENT, 20, RemoteMode.PARTIAL));
        applications.add(new Application(company3, "Développeur fullstack junior", Status.INTERVIEW, 7, RemoteMode.NONE));
        applications.add(new Application(company1, "Junior fullstack developer", Status.SENT, 14, RemoteMode.FULL));

        System.out.println(applications.size());

        for (int i = 0; i < applications.size(); i++) {
            System.out.println(i + 1 + ". " + applications.get(i));
        }

        applications.add(new Application(company3, "Développeur Java fullstack", Status.SENT, 0, RemoteMode.FULL));
        System.out.println("Taille de la liste après ajout d'une candidature : " + applications.size());
        applications.remove(applications.size() - 1);
        System.out.println("Taille de la liste après retrait de la dernière candidature : " + applications.size());
        System.out.println(applications.get(0));

        // Exercice 2 : streams, lambdas, Map, Set, Optional

        List<Application> urgentApplications = applications.stream()
                .filter(Application::isUrgent)
                .toList();
        System.out.println("Relances urgentes : " + urgentApplications.size());

        List<Application> applicationsToFollowUp = applications.stream()
                .filter(application -> (application.getStatus() == Status.SENT && application.getDaysSinceApplication() >= 7))
                .sorted(Comparator.comparingInt(Application::getDaysSinceApplication)
                        .reversed())
                .toList();
        System.out.println("Candidatures sans réponse : " + applicationsToFollowUp);

        System.out.println("Réponses reçues : " + applications.stream()
                .filter(application -> application.getStatus() != Status.SENT)
                .count() + "/" + applications.size());

        Map<Status, Long> applicationsByStatus = applications.stream()
                .collect(Collectors.groupingBy(Application::getStatus, Collectors.counting()));
        System.out.println("Regroupées par statut : " + applicationsByStatus);

        Set<Company> uniqueCompanies = applications.stream()
                .map(Application::getCompany)
                .collect(Collectors.toSet());
        System.out.println("Nombre d'entreprises uniques : " + uniqueCompanies.size());

        Optional<Application> topUrgentApplication = applications.stream()
                .filter(Application::isUrgent)
                .max(Comparator.comparingInt(Application::getDaysSinceApplication));
        System.out.println("Candidature la plus urgente : " + topUrgentApplication.map(Application::toString)
                .orElse("Aucune candidature urgente"));

        // Exercice 3 : exceptions

        try {
            Application application = findApplicationByPosition(applications, "Développeur React junior");
            System.out.println("Trouvée : " + application);
        } catch (ApplicationNotFoundException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            Application application = findApplicationByPosition(applications, "Serveur");
            System.out.println("Trouvée : " + application);
        } catch (ApplicationNotFoundException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            applications.add(new Application(company2, "Millionnaire", Status.SENT, -7, RemoteMode.FULL));
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

    }

    // Exercice 3 : exceptions
    public static Application findApplicationByPosition(List<Application> applications, String position) {
        return applications.stream()
                .filter(application -> application.getPosition()
                        .equalsIgnoreCase(position))
                .findFirst()
                .orElseThrow(() -> new ApplicationNotFoundException("Aucune candidature pour le poste " + position));
    }
}
