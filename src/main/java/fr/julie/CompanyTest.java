package fr.julie;

public class CompanyTest {
    public static void main(String[] args) {
        Company xwiki = new Company("XWiki", "Remote", true);
        Company sopra = new Company("Sopra Steria", "Nantes", false);

        System.out.println(xwiki.name() + ", " + sopra.name());

        System.out.println(xwiki);
        System.out.println(sopra);

        Company xwiki2 = new Company("XWiki", "Remote", true);
        // false
        System.out.println(xwiki == xwiki2);
        // true
        System.out.println(xwiki.equals(xwiki2));
    }
}
