package fr.julie;

public class Main {

    public static void main(String[] args) {
        String firstName = "Julie";
        int applicationsSent = 35;
        double yearsOfExperience = 1.0;
        boolean availableForRemote = true;
        final String TARGET_JOB = "Développeur fullstack - Java/React";

        System.out.println(firstName + " cherche un poste de " + TARGET_JOB + ", avec " + yearsOfExperience + " an d'expérience et " + applicationsSent + " candidatures envoyées. Remote : " + availableForRemote);
        System.out.println(firstName.toUpperCase());
        System.out.println(firstName.length());
    }

}
