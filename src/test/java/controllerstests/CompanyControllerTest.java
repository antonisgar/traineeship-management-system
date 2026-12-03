package controllerstests;

import static org.mockito.Mockito.*;
import org.springframework.test.context.ContextConfiguration;
import myy803.traineeshipmanagement.TraineeshipmanagementApplication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.List;
import myy803.traineeshipmanagement.controllers.CompanyController;
import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.services.CompanyService;
import myy803.traineeshipmanagement.services.NotificationsService;


@WebMvcTest(CompanyController.class)
@ContextConfiguration(classes = TraineeshipmanagementApplication.class)
@AutoConfigureMockMvc(addFilters = false)
class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CompanyService companyService;

    @MockBean
    private NotificationsService notificationsService;

    @BeforeEach
    void setupSecurityContext() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("testCompany");
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testCompanyHome() throws Exception {
        Company company = new Company();
        company.setUsername("testCompany");
        when(companyService.retrieveProfile("testCompany")).thenReturn(company);
        mockMvc.perform(get("/company/company-home"))
            .andExpect(status().isOk())
            .andExpect(view().name("/company/company-home"))
            .andExpect(model().attributeExists("company"))
            .andExpect(model().attribute("company", company));
    }
    
    @Test
    void testGoToUpdateProfile() throws Exception {
        Company company = new Company();
        company.setUsername("companyUser");
        when(companyService.retrieveProfile("testCompany")).thenReturn(company);
        mockMvc.perform(get("/company/go-to-update-profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("/company/company-update-profile"))
            .andExpect(model().attributeExists("company"))
            .andExpect(model().attribute("company", company));
    }
    
    @Test
    void testGoToProfile() throws Exception {
        Company company = new Company();
        company.setUsername("testCompany");
        when(companyService.retrieveProfile("testCompany")).thenReturn(company);
        mockMvc.perform(get("/company/profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("/company/company-profile"))
            .andExpect(model().attributeExists("company"))
            .andExpect(model().attribute("company", company));
    }
    
    @Test
    void testGetOfferedPositions() throws Exception {
        Company company = new Company();
        company.setUsername("testCompany");
        TraineeshipPosition p1 = new TraineeshipPosition();
        when(companyService.retrieveProfile("testCompany")).thenReturn(company);
        when(companyService.retrieveOfferedPositions(company)).thenReturn(List.of(p1));
        mockMvc.perform(get("/company/offered-positions"))
            .andExpect(status().isOk())
            .andExpect(view().name("/company/company-offered-positions"))
            .andExpect(model().attributeExists("positions"))
            .andExpect(model().attribute("positions", List.of(p1)));
    }
    
    @Test
    void testGetAssignedPositions() throws Exception {
        Company company = new Company();
        company.setUsername("testCompany");
        TraineeshipPosition p1 = new TraineeshipPosition();
        when(companyService.retrieveProfile("testCompany")).thenReturn(company);
        when(companyService.retrieveAssignedPositions(company)).thenReturn(List.of(p1));
        mockMvc.perform(get("/company/assigned-positions"))
            .andExpect(status().isOk())
            .andExpect(view().name("/company/company-assigned-positions"))
            .andExpect(model().attributeExists("positions"))
            .andExpect(model().attribute("positions", List.of(p1)));
    }

    @Test
    void testGoToAddPosition() throws Exception {
        mockMvc.perform(get("/company/go-to-add-position"))
            .andExpect(status().isOk())
            .andExpect(view().name("/company/company-new-position"))
            .andExpect(model().attributeExists("position"));
    }
 
    @Test
    void testUpdateProfile() throws Exception {
        Company dbCompany = new Company();
        dbCompany.setUsername("testCompany");
        when(companyService.retrieveProfile("testCompany")).thenReturn(dbCompany);
        Company formCompany = new Company();
        formCompany.setCompanyName("Test Name");
        formCompany.setCompanyLocation("Test Location");
        mockMvc.perform(post("/company/update-profile")
                .flashAttr("company", formCompany))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/company/company-home"));
        verify(companyService).saveProfile(any(Company.class));
    }
    
    @Test
    void testAddPosition() throws Exception {
        Company dbCompany = new Company();
        dbCompany.setUsername("testCompany");
        when(companyService.retrieveProfile("testCompany")).thenReturn(dbCompany);
        TraineeshipPosition formPosition = new TraineeshipPosition();
        formPosition.setTitle("Test Title");
        formPosition.setDescription("Test Description");
        mockMvc.perform(post("/company/add-position")
                .flashAttr("position", formPosition))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/company/company-home"));
        verify(companyService).createNewPosition(any(TraineeshipPosition.class));
    }

    @Test
    void testShowPositionDetails() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        position.setTitle("Test Title");
        Company company = new Company();
        company.setCompanyName("testCompany");
        position.setCompany(company);
        when(companyService.retrievePositionById(1)).thenReturn(position);
        mockMvc.perform(get("/company/show-position-details")
                .param("position_id", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("/company/company-position-details"))
            .andExpect(model().attributeExists("position"))
            .andExpect(model().attribute("position", position));
    }
    
    @Test
    void testDeleteOfferedPosition() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        when(companyService.retrievePositionById(1)).thenReturn(position);
        mockMvc.perform(get("/company/delete-offered-position")
                .param("position_id", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/company/offered-positions"));
        verify(companyService).deletePosition(position);
    }
    
    @Test
    void testEvaluateStudent() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        when(companyService.retrievePositionById(1)).thenReturn(position);
        StudentEvaluation evaluation = new StudentEvaluation();
        evaluation.setMotivation(5);
        evaluation.setEffectiveness(5);
        evaluation.setEfficiency(5);
        mockMvc.perform(post("/company/evaluate-student")
                .param("position_id", "1")
                .flashAttr("evaluation", evaluation))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/company/company-home"));
        verify(companyService).evaluateStudent(position, 5, 5, 5);
        verify(notificationsService).sendNotificationToStudentByCompanyForEvaluation(1, 5, 5, 5);
    }

}
