package controllerstests;

import static org.mockito.Mockito.*;
import org.springframework.test.context.ContextConfiguration;
import myy803.traineeshipmanagement.TraineeshipmanagementApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import myy803.traineeshipmanagement.controllers.AuthenticationController;
import myy803.traineeshipmanagement.domain.Role;
import myy803.traineeshipmanagement.services.CommitteeService;
import myy803.traineeshipmanagement.services.CompanyService;
import myy803.traineeshipmanagement.services.ProfessorService;
import myy803.traineeshipmanagement.services.StudentService;

@WebMvcTest(AuthenticationController.class)
@ContextConfiguration(classes = TraineeshipmanagementApplication.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @MockBean
    private CompanyService companyService;

    @MockBean
    private ProfessorService professorService;

    @MockBean
    private CommitteeService committeeService;
    
    @Test
    void testGoToLogin() throws Exception {
        mockMvc.perform(get("/authentication/go-to-login"))
            .andExpect(status().isOk())
            .andExpect(view().name("/authentication/login"));
    }
    
    @Test
    void testGoToRegister() throws Exception {
        mockMvc.perform(get("/authentication/go-to-register"))
            .andExpect(status().isOk())
            .andExpect(view().name("/authentication/register"));
    }
    
    @Test
    void testRegisterUserUsernameExists() throws Exception {
        when(studentService.usernameExists("test")).thenReturn(true);
        mockMvc.perform(post("/authentication/save")
                .param("username", "test")
                .param("password", "testPassword")
                .param("role", "STUDENT"))
            .andExpect(status().isOk())
            .andExpect(view().name("authentication/login"))
            .andExpect(model().attributeExists("error_register"));
    }

    @Test
    void testRegisterUserStudent() throws Exception {
        when(studentService.usernameExists("student")).thenReturn(false);
        mockMvc.perform(post("/authentication/save")
                .param("username", "student")
                .param("password", "studentPassword")
                .param("role", "STUDENT"))
            .andExpect(status().isOk())
            .andExpect(view().name("authentication/login"));
        verify(studentService).saveProfile(argThat(s ->
            s.getUsername().equals("student") &&
            s.getPassword().equals("studentPassword") &&
            s.getRole() == Role.STUDENT
        ));
    }
    
    @Test
    void testRegisterUserCompany() throws Exception {
        when(studentService.usernameExists("company")).thenReturn(false);
        when(companyService.usernameExists("company")).thenReturn(false);
        mockMvc.perform(post("/authentication/save")
                .param("username", "company")
                .param("password", "companyPassword")
                .param("role", "COMPANY"))
            .andExpect(status().isOk())
            .andExpect(view().name("authentication/login"));
        verify(companyService).saveProfile(argThat(c ->
            c.getUsername().equals("company") &&
            c.getPassword().equals("companyPassword") &&
            c.getRole() == Role.COMPANY
        ));
    }

    @Test
    void testRegisterUserProfessor() throws Exception {
        when(studentService.usernameExists("professor")).thenReturn(false);
        when(companyService.usernameExists("professor")).thenReturn(false);
        when(professorService.usernameExists("professor")).thenReturn(false);
        mockMvc.perform(post("/authentication/save")
                .param("username", "professor")
                .param("password", "professorPassword")
                .param("role", "PROFESSOR"))
            .andExpect(status().isOk())
            .andExpect(view().name("authentication/login"));
        verify(professorService).saveProfile(argThat(p ->
            p.getUsername().equals("professor") &&
            p.getPassword().equals("professorPassword") &&
            p.getRole() == Role.PROFESSOR
        ));
    }
    
    @Test
    void testRegisterUserCommittee() throws Exception {
        when(studentService.usernameExists("committee")).thenReturn(false);
        when(companyService.usernameExists("committee")).thenReturn(false);
        when(professorService.usernameExists("committee")).thenReturn(false);
        when(committeeService.usernameExists("committee")).thenReturn(false);
        mockMvc.perform(post("/authentication/save")
                .param("username", "committee")
                .param("password", "committeePassword")
                .param("role", "COMMITTEE"))
            .andExpect(status().isOk())
            .andExpect(view().name("authentication/login"));
        verify(committeeService).saveProfile(argThat(c ->
            c.getUsername().equals("committee") &&
            c.getPassword().equals("committeePassword") &&
            c.getRole() == Role.COMMITTEE
        ));
    }

}
