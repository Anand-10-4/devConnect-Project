package com.devconnect.DevConnect;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DevConnectIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long createDeveloper(
            String name,
            String email,
            String phone,
            String bio,
            String city,
            String skillsJsonArray,
            double years,
            String github,
            String linkedin) throws Exception {
        String payload = String.format("""
                {
                  "name": "%s",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "%s",
                  "city": "%s",
                  "skills": %s,
                  "yearsOfExperience": %s,
                  "gitHubUrl": "%s",
                  "linkedInUrl": "%s"
                }
                """, name, email, phone, bio, city, skillsJsonArray, years, github, linkedin);

        MvcResult result = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.developerId", notNullValue()))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.updatedAt", notNullValue()))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        assertFalse(root.has("ownedProjects"));
        assertFalse(root.has("enrolledProjects"));
        return root.get("developerId").asLong();
    }

    @Test
    void developerCrudSearchAndConflictFlows() throws Exception {
        long devId = createDeveloper(
                "Alice Test",
                "alice.test@devconnect.io",
                "9000000001",
                "Backend engineer",
                "Bengaluru",
                "[\"Java\", \"Spring Boot\"]",
                4.5,
                "alice-gh",
                "https://linkedin.com/in/alice-test");

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice Dup",
                                  "email": "alice.test@devconnect.io",
                                  "phoneNumber": "9000000002",
                                  "bio": "Duplicate email"
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/developers/{id}", devId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Alice Test")))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "Spring Boot")));

        mockMvc.perform(get("/api/v1/developers/{id}", 999999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "spring boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.developerId == " + devId + ")]", hasSize(1)));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "COBOL_NONEXISTENT"))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice Replaced",
                                  "email": "alice.replaced@devconnect.io",
                                  "phoneNumber": "9000000001",
                                  "bio": "Full stack engineer",
                                  "city": "Pune",
                                  "skills": ["Kotlin", "PostgreSQL"],
                                  "yearsOfExperience": 5.0,
                                  "gitHubUrl": "alice-gh-new",
                                  "linkedInUrl": "https://linkedin.com/in/alice-replaced"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerId", is((int) devId)))
                .andExpect(jsonPath("$.name", is("Alice Replaced")))
                .andExpect(jsonPath("$.city", is("Pune")))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Kotlin", "PostgreSQL")));

        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": "Patched bio only",
                                  "city": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Alice Replaced")))
                .andExpect(jsonPath("$.email", is("alice.replaced@devconnect.io")))
                .andExpect(jsonPath("$.bio", is("Patched bio only")))
                .andExpect(jsonPath("$.city", nullValue()))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Kotlin", "PostgreSQL")));

        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": null
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void projectCrudSearchDeveloperLookupAndConflictFlows() throws Exception {
        long ownerId = createDeveloper(
                "Owner Bob",
                "bob.owner@devconnect.io",
                "9000000011",
                "Tech Lead",
                "Mumbai",
                "[\"Java\", \"Docker\"]",
                7.0,
                "bob-gh",
                "https://linkedin.com/in/bob-owner");

        long memberId = createDeveloper(
                "Member Carol",
                "carol.member@devconnect.io",
                "9000000012",
                "Frontend Dev",
                "Delhi",
                "[\"React\", \"Java\"]",
                3.0,
                "carol-gh",
                "https://linkedin.com/in/carol-member");

        String createProjectPayload = String.format("""
                {
                  "title": "DevConnect Portal",
                  "description": "Developer matching platform",
                  "status": "OPEN",
                  "ownerId": %d,
                  "members": [
                    { "developerId": %d, "memberRole": "CONTRIBUTOR" }
                  ]
                }
                """, ownerId, memberId);

        MvcResult createResult = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProjectPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId", notNullValue()))
                .andExpect(jsonPath("$.owner.developerId", is((int) ownerId)))
                .andExpect(jsonPath("$.members", hasSize(1)))
                .andExpect(jsonPath("$.members[0].developerId", is((int) memberId)))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long projectId = createdNode.get("projectId").asLong();
        assertFalse(createdNode.get("owner").has("ownedProjects"));

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "title": "Dup Member Proj",
                                  "description": "Should fail",
                                  "ownerId": %d,
                                  "members": [
                                    { "developerId": %d, "memberRole": "CONTRIBUTOR" },
                                    { "developerId": %d, "memberRole": "ADMIN" }
                                  ]
                                }
                                """, ownerId, memberId, memberId)))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Ghost Project",
                                  "description": "Missing owner",
                                  "ownerId": 999999
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("DevConnect Portal")));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/projects/{id}", 999999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.projectId == " + projectId + ")]", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "react"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.projectId == " + projectId + ")]", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "FORTRAN_NONE"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/developers/{id}/projects", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.projectId == " + projectId + ")]", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", memberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.projectId == " + projectId + ")]", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", 999999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "title": "DevConnect v2",
                                  "description": "Updated description",
                                  "status": "IN_PROGRESS",
                                  "ownerId": %d,
                                  "members": [
                                    { "developerId": %d, "memberRole": "ADMIN" }
                                  ]
                                }
                                """, ownerId, memberId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("DevConnect v2")))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.members[0].memberRole", is("ADMIN")));

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "COMPLETED",
                                  "members": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("DevConnect v2")))
                .andExpect(jsonPath("$.description", is("Updated description")))
                .andExpect(jsonPath("$.status", is("COMPLETED")))
                .andExpect(jsonPath("$.members", hasSize(0)));
    }
}
