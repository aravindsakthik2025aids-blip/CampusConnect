package CampusConnect;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class CampusconnectBackendApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void allowsLocalFrontendOriginsToCallTheApi() throws Exception {
        mockMvc.perform(options("/api/events")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
    }

    @Test
    void usersCanCreateEventsAndRegisterWithAuthenticatedSessions() throws Exception {
        String organizerToken = signupAndLogin(
                "organizer@example.com", "ORGANIZER", "Organizer Password 123");
        String studentToken = signupAndLogin(
                "student@example.com", "STUDENT", "Student Password 123");

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Test Event",
                                  "description":"An integration test event",
                                  "category":"Technical",
                                  "eventDate":"2027-01-15",
                                  "eventTime":"10:30:00",
                                  "venue":"Main Hall",
                                  "capacity":1
                                }
                                """))
                .andExpect(status().isUnauthorized());

        MvcResult eventResult = mockMvc.perform(post("/api/events")
                        .header("Authorization", bearer(organizerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Test Event",
                                  "description":"An integration test event",
                                  "category":"Technical",
                                  "eventDate":"2027-01-15",
                                  "eventTime":"10:30:00",
                                  "venue":"Main Hall",
                                  "capacity":1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registrationCount").value(0))
                .andReturn();

        int eventId = Integer.parseInt(capture(
                eventResult.getResponse().getContentAsString(), "\"eventId\":(\\d+)"));

        String updatedEvent = """
                {
                  "title":"Updated Test Event",
                  "description":"Updated test details",
                  "category":"Technical",
                  "eventDate":"2027-01-15",
                  "eventTime":"11:00:00",
                  "venue":"Main Hall",
                  "capacity":1
                }
                """;
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(
                                "/api/events/" + eventId)
                        .header("Authorization", bearer(studentToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedEvent))
                .andExpect(status().isForbidden());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(
                                "/api/events/" + eventId)
                        .header("Authorization", bearer(organizerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedEvent))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Test Event"));

        mockMvc.perform(post("/api/registrations")
                        .header("Authorization", bearer(studentToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":" + eventId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REGISTERED"));

        mockMvc.perform(post("/api/registrations")
                        .header("Authorization", bearer(studentToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":" + eventId + "}"))
                .andExpect(status().isConflict());

        String secondStudentToken = signupAndLogin(
                "second-student@example.com", "STUDENT", "Another Password 123");
        mockMvc.perform(post("/api/registrations")
                        .header("Authorization", bearer(secondStudentToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":" + eventId + "}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/registrations")
                        .header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventTitle").value("Updated Test Event"));

        mockMvc.perform(get("/api/events/" + eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationCount").value(1));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].registrationCount").value(1));
    }

    @Test
    void signupDoesNotExposePasswordAndLoginRejectsInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"New Student",
                                  "email":"new-student@example.com",
                                  "password":"Strong Password 123",
                                  "role":"STUDENT"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email":"new-student@example.com",
                                  "password":"wrong password"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void organizerSignupRequiresInvitationCode() throws Exception {
        String signup = """
                {
                  "name":"New Organizer",
                  "email":"new-organizer@example.com",
                  "password":"Strong Password 123",
                  "role":"ORGANIZER"
                }
                """;
        mockMvc.perform(post("/api/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signup))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"New Organizer",
                                  "email":"new-organizer@example.com",
                                  "password":"Strong Password 123",
                                  "role":"ORGANIZER",
                                  "organizerCode":"test-organizer-invite"
                                }
                                """))
                .andExpect(status().isOk());
    }

    private String signupAndLogin(String email, String role, String password) throws Exception {
        mockMvc.perform(post("/api/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Test User",
                                  "email":"%s",
                                  "password":"%s",
                                  "role":"%s",
                                  "organizerCode":"test-organizer-invite"
                                }
                                """.formatted(email, password, role)))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email":"%s",
                                  "password":"%s"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        return capture(result.getResponse().getContentAsString(), "\"accessToken\":\"([^\"]+)\"");
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private String capture(String value, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(value);
        if (!matcher.find()) {
            throw new AssertionError("Expected value was not found in JSON response");
        }
        return matcher.group(1);
    }
}
