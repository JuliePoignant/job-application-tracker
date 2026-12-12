package fr.julie;

public class EmailReminder extends Reminder {

    public EmailReminder(Application application) {
        super(application);
    }

    @Override
    public String message(){
        return "Objet: relance de ma candidature pour le poste " + application.getPosition();
    }
}
