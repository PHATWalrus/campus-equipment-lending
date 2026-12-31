package edu.sst.campusequipmentlending;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:lab03-${random.uuid};DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Import(Lab03IntegrationTest.FailureController.class)
class Lab03IntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired LendingDeskProfileRepository profiles;
    @Autowired EquipmentItemRepository listings;

    @TestComponent
    @RestController
    static class FailureController {
        @GetMapping("/test/lab03-failure")
        public void fail() { throw new IllegalStateException("private diagnostic"); }
    }

    private String profile(String name, String email, String tags) {
        return "{\"deskName\":\"" + name + "\",\"email\":\"" + email
                + "\",\"equipmentSummary\":\"Useful equipment\",\"tags\":" + tags + "}";
    }

    private String listing(long owner, String name, String tags) {
        return "{\"assetName\":\"" + name + "\",\"description\":\"Useful equipment\",\"tags\":"
                + tags + ",\"ownerId\":" + owner + "}";
    }

    private long create(String path, String body) throws Exception {
        MvcResult result = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).path("id").asLong();
    }

    private String uniqueEmail() { return UUID.randomUUID() + "@example.com"; }

    private void error(String path, int expectedStatus, MvcResult result) throws Exception {
        JsonNode body = json.readTree(result.getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertEquals(expectedStatus, body.path("status").asInt());
        org.junit.jupiter.api.Assertions.assertEquals(path, body.path("path").asText());
        org.junit.jupiter.api.Assertions.assertTrue(body.path("message").isTextual());
        org.junit.jupiter.api.Assertions.assertTrue(body.path("errors").isObject());
    }

    @Test
    void crudValidationAndUnchangedData() throws Exception {
        String email = uniqueEmail();
        long owner = create("/api/profiles", profile("Camera desk", email, "[\"camera\"]"));
        long item = create("/api/listings", listing(owner, "Camera kit", "[\"camera\"]"));
        mvc.perform(get("/api/profiles/{id}", owner)).andExpect(status().isOk()).andExpect(jsonPath("$.email", is(email)));
        mvc.perform(get("/api/listings/{id}", item)).andExpect(status().isOk()).andExpect(jsonPath("$.ownerId", is((int) owner)));

        mvc.perform(put("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content(profile("Updated desk", email, "[]"))).andExpect(status().isOk());
        mvc.perform(put("/api/listings/{id}", item).contentType(MediaType.APPLICATION_JSON)
                .content(listing(owner, "Updated camera", "[]"))).andExpect(status().isOk());
        mvc.perform(patch("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"tags\":[\"camera\"]}")).andExpect(status().isOk());
        mvc.perform(patch("/api/listings/{id}", item).contentType(MediaType.APPLICATION_JSON)
                .content("{\"tags\":[]}")).andExpect(status().isOk());
        mvc.perform(patch("/api/listings/{id}", item).contentType(MediaType.APPLICATION_JSON)
                .content("{}")).andExpect(status().isOk());

        MvcResult invalid = mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                .content(profile(" ", "bad", "[\" \"]"))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", aMapWithSize(greaterThan(0)))).andReturn();
        error("/api/profiles", 400, invalid);
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                .content(listing(0, "x", "[]"))).andExpect(status().isBadRequest());
        mvc.perform(put("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"deskName\":\"No\"}")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/listings/{id}", item).contentType(MediaType.APPLICATION_JSON)
                .content("{\"assetName\":\"No\"}")).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"deskName\":null}")).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/listings/{id}", item).contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\":null}")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/{id}", owner)).andExpect(jsonPath("$.deskName", is("Updated desk")))
                .andExpect(jsonPath("$.tags[0]", is("camera")));
        mvc.perform(get("/api/listings/{id}", item)).andExpect(jsonPath("$.assetName", is("Updated camera")))
                .andExpect(jsonPath("$.tags", hasSize(0)));
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                .content(profile("Other desk", email.toUpperCase(), "[]"))).andExpect(status().isConflict());
    }

    @Test
    void paginatedQueriesAndBoundaries() throws Exception {
        String tag = "t" + UUID.randomUUID().toString().replace("-", "");
        long owner = create("/api/profiles", profile("First desk", uniqueEmail(), "[\"" + tag + "\"]"));
        long second = create("/api/profiles", profile("Second desk", uniqueEmail(), "[\"" + tag + "\"]"));
        long firstItem = create("/api/listings", listing(owner, "First item", "[\"" + tag + "\"]"));
        create("/api/listings", listing(owner, "Second item", "[\"" + tag + "\"]"));
        for (String route : new String[]{"/api/profiles", "/api/listings"}) {
            mvc.perform(get(route)).andExpect(status().isOk()).andExpect(jsonPath("$.page", is(0)))
                    .andExpect(jsonPath("$.size", is(10))).andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(2)))
                    .andExpect(jsonPath("$.first", is(true)));
        }
        for (String route : new String[]{"/api/profiles/search", "/api/listings/search"}) {
            mvc.perform(get(route).param("tag", "  " + tag.toUpperCase(java.util.Locale.ROOT) + "  ").param("size", "1"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.totalElements", is(2))).andExpect(jsonPath("$.totalPages", is(2)))
                    .andExpect(jsonPath("$.first", is(true))).andExpect(jsonPath("$.last", is(false)));
        }
        mvc.perform(get("/api/profiles/search").param("tag", tag).param("size", "1").param("page", "1"))
                .andExpect(jsonPath("$.content[0].id", is((int) second)));
        mvc.perform(get("/api/listings/by-owner/{id}", owner).param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id", is((int) firstItem)))
                .andExpect(jsonPath("$.totalElements", is(2)));
        mvc.perform(get("/api/listings/search").param("tag", tag).param("page", "2147483647"))
                .andExpect(jsonPath("$.content", hasSize(0))).andExpect(jsonPath("$.totalElements", is(2)));
        mvc.perform(get("/api/listings/search").param("tag", "missing-" + tag.substring(0, 24)))
                .andExpect(jsonPath("$.content", hasSize(0))).andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true))).andExpect(jsonPath("$.last", is(true)));
    }

    @Test
    void trimsBeforeValidationAndRejectsWrongJsonTypes() throws Exception {
        long owner = create("/api/profiles", profile("  AV  ", uniqueEmail(), "[\"  media  \"]"));
        mvc.perform(get("/api/profiles/{id}", owner))
                .andExpect(jsonPath("$.deskName", is("AV")))
                .andExpect(jsonPath("$.tags[0]", is("media")));
        String elevenTags = "[" + "\"media\",".repeat(10) + "\"media\"]";
        mvc.perform(patch("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"tags\":" + elevenTags + "}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.tags").isString());
        mvc.perform(patch("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"deskName\":66}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.deskName").isString());
        mvc.perform(patch("/api/profiles/{id}", owner).contentType(MediaType.APPLICATION_JSON)
                .content("{} {}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                .content(listing(owner, "Camera", "[]").replace("\"ownerId\":" + owner, "\"ownerId\":" + owner + ".5")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.ownerId").isString());
    }

    @Test
    void findsLegacyTagsWithPaddingOnBothResources() throws Exception {
        var owner = profiles.save(new LendingDeskProfile(
                "Audio desk", uniqueEmail(), "Audio recording equipment", Set.of("  legacy optics ", "\tLEGACY OPTICS ")));
        listings.save(new EquipmentItem(
                "Legacy camera", "Mirrorless camera", Set.of("\tlegacy optics\u2003", " LEGACY OPTICS "), owner));

        for (String route : new String[]{"/api/profiles/search", "/api/listings/search"}) {
            mvc.perform(get(route).param("tag", "  Legacy Optics ").param("size", "1"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.totalElements", is(1)));
        }
    }

    @Test
    void errorsAndFrameworkStatuses() throws Exception {
        for (String path : new String[]{"/api/profiles/0", "/api/listings/-1", "/api/listings/by-owner/0",
                "/api/profiles?page=-1", "/api/listings?size=101", "/api/listings?size=0",
                "/api/profiles/search", "/api/profiles/not-a-number"}) {
            mvc.perform(get(path)).andExpect(status().isBadRequest());
        }
        mvc.perform(get("/api/listings/search").param("tag", " ")).andExpect(status().isBadRequest());
        for (String path : new String[]{"/api/profiles/99999999", "/api/listings/99999999", "/api/listings/by-owner/99999999"}) {
            error(path, 404, mvc.perform(get(path)).andExpect(status().isNotFound()).andReturn());
        }
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/profiles/1")).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/profiles").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
        MvcResult failure = mvc.perform(get("/test/lab03-failure")).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message", is("Internal server error")))
                .andExpect(jsonPath("$.errors", anEmptyMap())).andReturn();
        error("/test/lab03-failure", 500, failure);
    }
}
