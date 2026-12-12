package fr.julie;

public class ConsoleReminder extends Reminder {

    public ConsoleReminder(Application application) {
        super(application);
    }

    @Override
    public String message() {
        return "[RAPPEL] : relancer la candidature pour le poste " + application.getPosition();
    }
}
