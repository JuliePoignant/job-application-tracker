package fr.julie;

public class ApplicationTest {
    public static void main() {
        Company xwiki = new Company("XWiki", "Remote", true);
        Company sopra = new Company("Sopra Steria", "Nantes", false);

        Application application1 = new Application(xwiki, "Développeur junior fullstack", "SENT", 3);
        Application application2 = new Application(xwiki, "Développeur frontend JavaScript", "SENT", 14);
        Application application3 = new Application(sopra, "Développeur junior (candidature spontanée)", "SENT", 20);

        System.out.println(application1);
        System.out.println(application2);
        System.out.println(application3);

        application2.setStatus("REJECTED");

        System.out.println(application2);
    }
}
