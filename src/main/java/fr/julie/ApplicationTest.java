package fr.julie;

public class ApplicationTest {
    public static void main() {
        Company xwiki = new Company("XWiki", "Remote", true);
        Company sopra = new Company("Sopra Steria", "Nantes", false);

        Application application1 = new Application(xwiki, "Développeur junior fullstack", Status.SENT, 3);
        Application application2 = new Application(xwiki, "Développeur frontend JavaScript", Status.SENT, 14);
        Application application3 = new Application(sopra, "Développeur junior (candidature spontanée)", Status.SENT, 20);

        System.out.println(application1);
        System.out.println(application2);
        System.out.println(application3);

        application2.setStatus(Status.REJECTED);

        System.out.println(application2);

    }
}
