package fr.julie;

public abstract class Reminder {

    protected final Application application;

    public Reminder(Application application) {
        this.application = application;
    }

    public abstract String message();

    public void print() {
        System.out.println(message());
    }
}
