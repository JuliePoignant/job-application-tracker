package fr.julie.service;

import fr.julie.Application;
import fr.julie.ApplicationNotFoundException;
import fr.julie.Company;
import fr.julie.RemoteMode;
import fr.julie.Status;
import fr.julie.dto.ApplicationResponse;
import fr.julie.dto.CreateApplicationRequest;
import fr.julie.repository.ApplicationRepository;
import fr.julie.repository.CompanyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private ApplicationService service;

    @Test
    void createApplication_existingCompany_reusesIt() {
        Company company = new Company("XWiki", "Nantes");
        CreateApplicationRequest request = new CreateApplicationRequest("XWiki", "Nantes", "Développeuse Java",
                Status.SENT, 0, RemoteMode.FULL
        );

        when(companyRepository.findByNameAndCity("XWiki", "Nantes")).thenReturn(Optional.of(company));
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> {
            Application saved = invocation.getArgument(0);
            Field idField = Application.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(saved, 1L);
            return saved;
        });

        ApplicationResponse response = service.createApplication(request);

        assertEquals("XWiki", response.companyName());
        assertEquals("Développeuse Java", response.position());
        assertEquals(1L, response.id());
        verify(companyRepository, never()).save(any());
        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    void getApplicationById_unknownId_throwNotFound() throws Exception {
        long unknownId = 999L;

        when(applicationRepository.findById(unknownId)).thenReturn(Optional.empty());
        assertThrows(ApplicationNotFoundException.class, () -> service.getApplicationById(unknownId));
    }
}
