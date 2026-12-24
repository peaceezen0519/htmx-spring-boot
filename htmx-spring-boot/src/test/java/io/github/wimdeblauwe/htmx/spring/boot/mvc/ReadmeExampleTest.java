package io.github.wimdeblauwe.htmx.spring.boot.mvc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Keeps the example in the README correct.
 */
@WebMvcTest(ReadmeExampleTest.GreetingController.class)
@ContextConfiguration(classes = ReadmeExampleTest.GreetingController.class)
@WithMockUser
class ReadmeExampleTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullPageForTheBrowser() throws Exception {
        mockMvc.perform(get("/greeting"))
               .andExpect(status().isOk())
               .andExpect(header().stringValues("Vary", "HX-Request"))
               .andExpect(header().doesNotExist("HX-Trigger"))
               .andExpect(content().string("<html><body><h1>Hello</h1></body></html>"));
    }

    @Test
    void fragmentForHtmx() throws Exception {
        mockMvc.perform(get("/greeting").header("HX-Request", "true"))
               .andExpect(status().isOk())
               .andExpect(header().stringValues("Vary", "HX-Request"))
               .andExpect(header().string("HX-Trigger", "greeted"))
               .andExpect(content().string("<h1>Hello</h1>"));
    }

    @RestController
    static class GreetingController {

        @GetMapping("/greeting")
        String page() {
            return "<html><body><h1>Hello</h1></body></html>";
        }

        @HxRequest
        @HxTrigger("greeted")
        @GetMapping("/greeting")
        String fragment() {
            return "<h1>Hello</h1>";
        }
    }

}
