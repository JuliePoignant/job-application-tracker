package fr.julie;

public record Company(String name, String city, boolean remote) {

    @Override
    public String toString() {
        String message = remote ? "remote" : "hybride ou sur place";
        return name + " (" + city + ", " + message + ")";
    }
}
