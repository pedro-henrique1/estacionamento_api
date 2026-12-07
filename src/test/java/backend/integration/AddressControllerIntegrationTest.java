package backend.integration;

import backend.apiestacionamento.repository.AddressesRepository;
import backend.apiestacionamento.repository.EstablishmentRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class AddressControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String DEFAULT_CNPJ = "12.345.678/0001-90";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EstablishmentRepository establishmentRepository;

    @Autowired
    private AddressesRepository addressesRepository;

    private Long establishmentId;

    private String establishmentJson(String cnpj) {
        return """
                {
                  "name": "Estacionamento Teste",
                  "cnpj": "%s",
                  "phone": "(31) 99999-9999",
                  "vacancies_motorcycles": 10,
                  "vacancies_car": 20
                }
                """.formatted(cnpj);
    }

    private String addressJson(Integer id, String street, int number) {
        String idField = id != null ? "\"id\": %d,".formatted(id) : "";
        return """
                {
                  %s
                  "number": %d,
                  "complement": "Sala 1",
                  "street": "%s",
                  "neighborhood": "Centro",
                  "city": "Belo Horizonte",
                  "state": "MG",
                  "postal_code": "30110-000",
                  "country": "Brasil",
                  "establishment": %d
                }
                """.formatted(idField, number, street, establishmentId);
    }

    @BeforeEach
    void setup() throws Exception {
        addressesRepository.deleteAll();
        establishmentRepository.deleteAll();

        String response = mockMvc.perform(post("/establishments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(establishmentJson(DEFAULT_CNPJ)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        establishmentId = ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    @Test
    void shouldCreateAddress() throws Exception {
        mockMvc.perform(post("/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(null, "Av. Afonso Pena", 100)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.street").value("Av. Afonso Pena"))
                .andExpect(jsonPath("$.city").value("Belo Horizonte"));
    }

    @Test
    void shouldReturnAllAddresses() throws Exception {
        mockMvc.perform(post("/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(null, "Rua da Bahia", 200)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/address"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].street").value("Rua da Bahia"));
    }

    @Test
    void shouldReturnAddressById() throws Exception {
        String response = mockMvc.perform(post("/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(null, "Rua dos Tupis", 300)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer addressId = ((Number) JsonPath.read(response, "$.id")).intValue();

        mockMvc.perform(get("/address/{id}", addressId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(addressId))
                .andExpect(jsonPath("$.street").value("Rua dos Tupis"));
    }

    @Test
    void shouldUpdateAddress() throws Exception {
        String response = mockMvc.perform(post("/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(null, "Rua Antiga", 10)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer addressId = ((Number) JsonPath.read(response, "$.id")).intValue();

        mockMvc.perform(put("/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(addressId, "Rua Nova", 20)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['message:']").value("Endereço atualizado com successo"));
    }

    @Test
    void shouldDeleteAddress() throws Exception {
        String response = mockMvc.perform(post("/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson(null, "Rua Para Deletar", 50)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer addressId = ((Number) JsonPath.read(response, "$.id")).intValue();

        mockMvc.perform(delete("/address/{id}", addressId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['message:']").value("Endereço deletado com sucesso"));

        assertFalse(addressesRepository.existsById(addressId));
    }
}
