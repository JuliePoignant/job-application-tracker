package fr.julie;

public class ApplicationStats {
    public static void main(String[] args) {
        String[] companies = {"XWiki", "Sopra Steria", "Nexorlio", "TalentTekPro", "NEXTEP-IT"};

        for (int i = 0; i < companies.length; i++) {
            System.out.println(i + 1 + ". " + companies[i]);
        }

        for (String company : companies) {
            if (company.length() > 6) {
                System.out.println(company);
            }
        }

        String[] statuses = {"SENT", "SENT", "INTERVIEW", "REJECTED", "SENT", "OFFER"};

        int count = 0;

        for (String status : statuses) {
            if (status.equals("SENT")) {
                count++;
            }
        }

        System.out.println(count);
        System.out.println(statuses.length);

        double responses = statuses.length - count;
        double percentage = responses * 100 / statuses.length;

        System.out.printf("%.1f%% de réponses obtenues%n", percentage);

    }
}
