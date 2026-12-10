package ua.edu.duikt.logsage.analysis;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:logsage-tests;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class AnalysisApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void createsProjectAndPersistsGroupedReport() throws Exception {
        String response=mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"billing-api-test\",\"environment\":\"Тестування\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber()).andReturn().getResponse().getContentAsString();
        long id=mapper.readTree(response).get("id").asLong();
        MockMultipartFile file=new MockMultipartFile("file","startup.log","text/plain",("2026-12-10 11:10:00 ERROR [main] ua.app.Store - SQL connection timeout\n"
                +" at ua.app.Store.connect(Store.java:21)\n2026-12-10 11:11:00 ERROR [main] ua.app.Store - SQL connection timeout\n"
                +" at ua.app.Store.connect(Store.java:21)\n").getBytes());
        mvc.perform(multipart("/api/v1/projects/{id}/analyses",id).file(file))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.totalFindings").value(1))
                .andExpect(jsonPath("$.findings[0].occurrenceCount").value(2))
                .andExpect(jsonPath("$.findings[0].category").value("DATABASE_OR_CONNECTION"));
        mvc.perform(get("/api/v1/projects/{id}/analyses",id)).andExpect(status().isOk()).andExpect(jsonPath("$[0].originalFilename").value("startup.log"));
    }

    @Test
    void rejectsBlankProjectNameAndUnsupportedUpload() throws Exception {
        mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\" \",\"environment\":\"Розробка\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
        String response=mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"upload-validation-test\",\"environment\":\"Розробка\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id=mapper.readTree(response).get("id").asLong();
        MockMultipartFile file=new MockMultipartFile("file","payload.exe","application/octet-stream",new byte[]{1,2});
        mvc.perform(multipart("/api/v1/projects/{id}/analyses",id).file(file))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString(".log")));
    }
}
