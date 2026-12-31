package edu.sst.campusequipmentlending;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:campus-equipment-lending-lab02",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CampusEquipmentLendingApiTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private EquipmentItemRepository listings;

    @Autowired
    private LendingDeskProfileRepository profiles;

    @BeforeEach
    void clearDatabase() {
        listings.deleteAll();
        profiles.deleteAll();
    }

    @Test
    void createsFindsReplacesAndPatchesProfiles() throws Exception {
        mvc.perform(get("/api/profiles")).andExpect(jsonPath("$.content").isEmpty());
        long id = createProfile("Media-Desk@Example.test");

        mvc.perform(get("/api/profiles")).andExpect(jsonPath("$.content.length()").value(1));
        mvc.perform(get("/api/profiles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.deskName").value("Media Lab Lending Desk"))
                .andExpect(jsonPath("$.email").value("media-desk@example.test"))
                .andExpect(jsonPath("$.equipmentSummary").value("Camera and audio equipment"))
                .andExpect(jsonPath("$.tags").value(containsInAnyOrder("media", "Media")));
        mvc.perform(get("/api/profiles/search").param("tag", "mEdIa"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1));
        mvc.perform(get("/api/profiles/search").param("tag", "med"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty());

        json(put("/api/profiles/{id}", id), """
                {"deskName":"AV Lending","email":"MEDIA-DESK@EXAMPLE.TEST","equipmentSummary":"Audio equipment","tags":["audio"]}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.deskName").value("AV Lending"))
                .andExpect(jsonPath("$.tags[0]").value("audio"));
        json(patch("/api/profiles/{id}", id), """
                {"equipmentSummary":"Wireless audio equipment"}
                """).andExpect(status().isOk());
        mvc.perform(get("/api/profiles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deskName").value("AV Lending"))
                .andExpect(jsonPath("$.email").value("media-desk@example.test"))
                .andExpect(jsonPath("$.equipmentSummary").value("Wireless audio equipment"))
                .andExpect(jsonPath("$.tags[0]").value("audio"));
    }

    @Test
    void createsFindsReassignsAndPatchesListings() throws Exception {
        long oldOwner = createProfile("first@example.test");
        long newOwner = createProfile("second@example.test");
        mvc.perform(get("/api/listings")).andExpect(jsonPath("$.content").isEmpty());
        long id = createListing(oldOwner);

        mvc.perform(get("/api/listings")).andExpect(jsonPath("$.content.length()").value(1));
        mvc.perform(get("/api/listings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014"))
                .andExpect(jsonPath("$.description").value("Mirrorless camera kit with battery and bag"))
                .andExpect(jsonPath("$.tags").value(containsInAnyOrder("camera", "CAMERA")))
                .andExpect(jsonPath("$.ownerId").value(oldOwner))
                .andExpect(jsonPath("$.owner").doesNotExist());
        mvc.perform(get("/api/listings/search").param("tag", "CaMeRa"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1));
        mvc.perform(get("/api/listings/search").param("tag", "cam"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty());
        mvc.perform(get("/api/listings/by-owner/{id}", oldOwner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(id));

        json(put("/api/listings/{id}", id), """
                {"assetName":"Camera CAM-014 refurbished","description":"Camera body","tags":["optics"],"ownerId":%d}
                """.formatted(newOwner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.ownerId").value(newOwner));
        json(patch("/api/listings/{id}", id), """
                {"description":"Camera body with battery"}
                """).andExpect(status().isOk());
        mvc.perform(get("/api/listings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014 refurbished"))
                .andExpect(jsonPath("$.description").value("Camera body with battery"))
                .andExpect(jsonPath("$.tags[0]").value("optics"))
                .andExpect(jsonPath("$.ownerId").value(newOwner));
        mvc.perform(get("/api/listings/by-owner/{id}", oldOwner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty());
        mvc.perform(get("/api/listings/by-owner/{id}", newOwner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(id));
    }

    @Test
    void rejectsInvalidInputUnknownRecordsAndDuplicateEmails() throws Exception {
        long owner = createProfile("media-desk@example.test");
        long otherOwner = createProfile("other@example.test");
        long listing = createListing(owner);
        long unknown = Long.MAX_VALUE;

        json(post("/api/profiles"), profileBody("MEDIA-DESK@example.test")).andExpect(status().isConflict());
        json(patch("/api/profiles/{id}", otherOwner), """
                {"email":"MEDIA-DESK@example.test"}
                """).andExpect(status().isConflict());
        json(post("/api/profiles"), profileBody("invalid")).andExpect(status().isBadRequest());
        json(put("/api/profiles/{id}", owner), """
                {"deskName":"Incomplete"}
                """).andExpect(status().isBadRequest());
        json(patch("/api/profiles/{id}", owner), """
                {"tags":null}
                """).andExpect(status().isBadRequest());
        json(patch("/api/listings/{id}", listing), """
                {"ownerId":null}
                """).andExpect(status().isBadRequest());
        json(patch("/api/listings/{id}", listing), """
                {"assetName":" "}
                """).andExpect(status().isBadRequest());
        json(patch("/api/listings/{id}", listing), """
                {"tags":[null]}
                """).andExpect(status().isBadRequest());

        mvc.perform(get("/api/profiles/{id}", unknown)).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/{id}", unknown)).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/by-owner/{id}", unknown)).andExpect(status().isNotFound());
        json(post("/api/listings"), listingBody(unknown)).andExpect(status().isNotFound());
        json(post("/api/listings"), listingBody(owner).replace("\"ownerId\":" + owner, "\"ownerId\":" + owner + ".9"))
                .andExpect(status().isBadRequest());
        json(patch("/api/profiles/{id}", owner), """
                {"deskName":" "}
                """).andExpect(status().isBadRequest());
        json(patch("/api/listings/{id}", listing), """
                {"assetName":"Rejected","ownerId":%d}
                """.formatted(unknown)).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/{id}", listing))
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014"))
                .andExpect(jsonPath("$.ownerId").value(owner));
    }

    private long createProfile(String email) throws Exception {
        return createdId(json(post("/api/profiles"), profileBody(email)), "/api/profiles/");
    }

    private long createListing(long owner) throws Exception {
        return createdId(json(post("/api/listings"), listingBody(owner)), "/api/listings/");
    }

    private long createdId(ResultActions response, String path) throws Exception {
        String body = response.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(body).required("id").asLong();
        response.andExpect(header().string("Location", path + id));
        return id;
    }

    private ResultActions json(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request.contentType(APPLICATION_JSON).content(body));
    }

    private static String profileBody(String email) {
        return """
                {"deskName":"Media Lab Lending Desk","email":"%s","equipmentSummary":"Camera and audio equipment","tags":["media","Media"]}
                """.formatted(email);
    }

    private static String listingBody(long owner) {
        return """
                {"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera","CAMERA"],"ownerId":%d}
                """.formatted(owner);
    }
}
