package ma.enset.creditservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:secu", "spring.datasource.username=sa",
        "spring.datasource.password=", "eureka.client.enabled=false",
        "outbox.initial-delay=3600000", "spring.kafka.admin.auto-create=false"})
@AutoConfigureMockMvc
class DemandeSecurityTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    DemandeService service;

    private static RequestPostProcessor client(long id) {
        return jwt().jwt(j -> j.claim("customer_id", id)).authorities(new SimpleGrantedAuthority("ROLE_CLIENT"));
    }

    @Test
    void droitsAppliquesCoteServeur() throws Exception {
        String ref = service.deposer(1L, BigDecimal.valueOf(5_000), 12, Demande.Canal.ANGULAR).getReference();
        mvc.perform(get("/demandes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/demandes/" + ref).with(client(1))).andExpect(status().isOk());
        mvc.perform(get("/demandes/" + ref).with(client(2))).andExpect(status().isForbidden());
        mvc.perform(get("/demandes/stats").with(client(1))).andExpect(status().isForbidden());
        mvc.perform(put("/demandes/" + ref + "/decision").with(client(1))
                .contentType("application/json").content("{\"accepte\":true,\"motif\":\"ok\"}"))
                .andExpect(status().isForbidden());
    }
}
