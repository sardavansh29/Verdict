package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FilmFestivalSubmissionPortalApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FilmEntryRepository filmEntryRepository;

    @Autowired
    private FilmmakerProfileRepository filmmakerProfileRepository;

    @BeforeEach
    void cleanDatabase() {
        filmEntryRepository.deleteAll();
        filmmakerProfileRepository.deleteAll();
    }

    @Test
    void createsSearchesAndPatchesProfilesAndListings() throws Exception {
        String profileJson = """
                {"name":"Mira Sen","email":"mira@example.test","bio":"Independent documentary filmmaker","tags":["documentary"]}
                """;
        MvcResult profileResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("mira@example.test"))
                .andReturn();
        long profileId = idFrom(profileResult);

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(profileId));

        mockMvc.perform(get("/api/profiles/{id}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mira Sen"));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mira Sen\",\"email\":\"mira@example.test\",\"bio\":\"Documentary filmmaker\",\"tags\":[\"documentary\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Documentary filmmaker"));

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mira S.\",\"bio\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mira S."))
                .andExpect(jsonPath("$.bio").value("Documentary filmmaker"));

        mockMvc.perform(get("/api/profiles/search").param("tag", "DOCUMENTARY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Mira S."));

        mockMvc.perform(get("/api/profiles/search").param("tag", "animation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        String entryJson = """
                {"title":"Night Market","synopsis":"Short documentary about an evening market","tags":["short-film"],"ownerId":%d}
                """.formatted(profileId);
        MvcResult entryResult = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entryJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(profileId))
                .andReturn();
        long entryId = idFrom(entryResult);

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(entryId));

        mockMvc.perform(get("/api/listings/{id}", entryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Night Market"));

        mockMvc.perform(put("/api/listings/{id}", entryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entryJson.replace("Night Market", "Night Market Final")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Night Market Final"));

        mockMvc.perform(patch("/api/listings/{id}", entryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Night Market Updated\",\"synopsis\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Night Market Updated"))
                .andExpect(jsonPath("$.synopsis").value("Short documentary about an evening market"));

        mockMvc.perform(get("/api/listings/search").param("tag", "SHORT-FILM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Night Market Updated"));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Night Market Updated"));
    }

    @Test
    void returnsExpectedErrorsForInvalidMissingAndDuplicateInputs() throws Exception {
        String profileJson = """
                {"name":"Asha Rao","email":"asha@example.test","bio":"Film director","tags":["drama"]}
                """;

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson.replace("asha@example.test", "ASHA@example.test")))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Missing Owner\",\"synopsis\":\"Test entry\",\"tags\":[\"drama\"],\"ownerId\":999}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"bad\",\"bio\":\"\",\"tags\":[]}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/by-owner/999"))
                .andExpect(status().isNotFound());
    }

    private long idFrom(MvcResult result) throws Exception {
        String value = result.getResponse().getContentAsString();
        int start = value.indexOf("\"id\":") + 5;
        int end = value.indexOf(',', start);
        return Long.parseLong(value.substring(start, end));
    }
}
