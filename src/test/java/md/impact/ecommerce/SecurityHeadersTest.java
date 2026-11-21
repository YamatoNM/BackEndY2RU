package md.impact.ecommerce;



import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityHeadersTest {

    @Autowired
    MockMvc mvc;

    @Test
    void swagger_ui_skips_frame_protection_because_it_is_embedded()
            throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Option", "nosniff"))
                .andExpect(header().doesNotExist("X-Frame-Option"));
    }

    @Test
    void register_with_an_absurdly_long_password_is_rejected_before_hashing()
            throws Exception {
        String hugePassword = "a".repeat(500);
        String body = "{\"email\":\"example@impact.com.md\",\"password\":\"
                + hugePassword + "\"}";

        //{"email":"example@impact.md","password":"aaaa..."}

        mvc.perform(post("/api/auth/register").contentType(
                                MediaType.APPLICATION_JSON)
                        .contentType(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    void sqli_shaped_filter_value_is_rejected_cleanly_not_a_blank_500()
            throws Exception {
        mvc.perform(get("/api/product")
                .param("category", "1 or 1=1"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(400))
                    .andExpect(jsonPath("$.message")
                            .value("Invalid parameter:category♿"));

    }
}


