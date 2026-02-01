package de.unibremen.cs.swp.bokerfi.reproduction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ConfigurationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthCheckShouldWorkOnV1() throws Exception {
        mockMvc.perform(get("/v1/health"))
                .andExpect(status().isOk());
    }

    @Test
    void healthCheckShouldFailOnRoot() throws Exception {
        // This confirms why the previous test run failed (it was checking /health or
        // /api/health which isn't mapped/allowed)
        // We expect 403 or 404 depending on security match
        mockMvc.perform(get("/health"))
                .andExpect(status().isForbidden()); // Security config catches it -> 403
    }
}
