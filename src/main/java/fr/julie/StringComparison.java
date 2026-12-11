package fr.julie;

public class StringComparison {
    public static void main (String[] args) {
        String status1 = "SENT";
        String status2 = "SENT";
        String status3 = new String("SENT");

        // true, Java réutilise le même objet pour les deux littéraux "SENT", c'est le string pool
        System.out.println(status1 == status2);

        // false, car new String("SENT") force la création d'un nouvel objet, même si le texte est identique. Les références sont différentes
        System.out.println(status1 == status3);

        // true, .equals() compare le contenu, caractère par caractère
        System.out.println(status1.equals(status3));

        // false, .equals() prend ne compte la casse
        System.out.println("sent".equals(status1));

        // true, .equalsIgnoreCase() ne prend pas en compte la casse
        System.out.println("sent".equalsIgnoreCase(status1));
    }
}
