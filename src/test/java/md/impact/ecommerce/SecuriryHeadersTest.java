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

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityHeadersTest {

    @Autowired
    MockMvc mvc;

    @Test
    void swagger_ui_skips_frame_protection_because_it_is_embedded()
        throws Exception{
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().doesNotExist("X-Frame-Option"));
    })}


@Test register_with_an_absurd_long_password_is_rejected_before_hashing(){
    trows Exception{
        String absurdLongPassword = "a".repeat(1000);
        String body = "{\"email\":\"example@sasha.com\",\"password\":\"" + absurdLongPassword + "\"}";
        // {"email":"example@sasha.com","password":"aaaaaaaa...."}
    mvc.perform(post("/api/v1/auth/register").contentType(
                MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
void sqli_shaped_filter_value_is_rejected_cleanly_not_a_blank_500() 
    throws Exception{
    mvc.perform(get("/api/products").param("category", "1 or 1=1"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.message").value("Invalid parameter: category♿"));

}