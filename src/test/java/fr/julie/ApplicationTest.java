package fr.julie;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationTest {

    private final Company company = new Company("Entreprise 1", "Nantes", false);

    private final List<Application> applications = List.of(
            new Application(company, "Développeur React junior", Status.SENT, 3),
            new Application(company, "Java / React developer", Status.SENT, 20)
    );

    @Test
    void followUpMessage_beforeThreshold() {
        Application application = new Application(company, "Développeur junior", Status.SENT, 6);
        assertEquals("Pas encore", application.followUpMessage());
    }

    @Test
    void followUpMessage_atThreshold() {
        Application application = new Application(company, "Développeur junior", Status.SENT, 7);
        assertEquals("A relancer", application.followUpMessage());
    }

    @Test
    void followUpMessage_atUrgentThreshold() {
        Application application = new Application(company, "Développeur junior", Status.SENT, 14);
        assertEquals("A relancer", application.followUpMessage());
        assertFalse(application.isUrgent());
    }

    @Test
    void followUpMessage_aboveUrgentThreshold() {
        Application application = new Application(company, "Développeur junior", Status.SENT, 15);
        assertEquals("Relance urgente", application.followUpMessage());
        assertTrue(application.isUrgent());
    }

    @Test
    void followUpMessage_withResponse() {
        Application application = new Application(company, "Développeur junior", Status.REJECTED, 30);
        assertEquals("Réponse déjà reçue", application.followUpMessage());
    }

    @Test
    void isUrgent_withResponse() {
        Application application = new Application(company, "Développeur junior", Status.OFFER, 30);
        assertFalse(application.isUrgent());
    }

    @Test
    void constructor_rejectsNegativeDays() {
        assertThrows(IllegalArgumentException.class, () -> new Application(company, "Développeur junior", Status.SENT, -3));
    }

    @Test
    void findApplicationByPosition_ignoresCase() {
        Application found = ApplicationTracker.findApplicationByPosition(applications, "java / react DEVELOPER");
        assertEquals("Java / React developer", found.getPosition());
    }

    @Test
    void findApplicationByPosition_notFound() {
        assertThrows(ApplicationNotFoundException.class, () -> ApplicationTracker.findApplicationByPosition(applications, "Cuisinier"));
    }
}
