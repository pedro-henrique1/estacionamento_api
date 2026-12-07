package backend.integration;

import backend.apiestacionamento.model.Establishment;
import backend.apiestacionamento.model.Vehicle;
import backend.apiestacionamento.model.VehicleLog;
import backend.apiestacionamento.repository.EstablishmentRepository;
import backend.apiestacionamento.repository.VehicleLogRepository;
import backend.apiestacionamento.repository.VehicleRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class VehicleLogControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String DEFAULT_CNPJ = "12.345.678/0001-90";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EstablishmentRepository establishmentRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private VehicleLogRepository vehicleLogRepository;

    private Long establishmentId;
    private Establishment establishmentEntity;
    private Vehicle vehicleEntity;

    private String establishmentJson(String cnpj, int vacanciesCar, int vacanciesMotorcycles) {
        return """
                {
                  "name": "Estacionamento Teste",
                  "cnpj": "%s",
                  "phone": "(31) 99999-9999",
                  "vacancies_motorcycles": %d,
                  "vacancies_car": %d
                }
                """.formatted(cnpj, vacanciesMotorcycles, vacanciesCar);
    }

    private String vehicleLogJson(Long establishment, Long vehicle, LocalDateTime entryTime, LocalDateTime exitTime) {
        String entryField = entryTime != null ? "\"%s\"".formatted(entryTime) : "null";
        String exitField = exitTime != null ? "\"%s\"".formatted(exitTime) : "null";
        return """
                {
                  "establishment": %d,
                  "vehicle": %d,
                  "entryTime": %s,
                  "exitTime": %s
                }
                """.formatted(establishment, vehicle, entryField, exitField);
    }

    @BeforeEach
    void setup() throws Exception {
        vehicleLogRepository.deleteAll();
        vehicleRepository.deleteAll();
        establishmentRepository.deleteAll();

        String response = mockMvc.perform(post("/establishments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(establishmentJson(DEFAULT_CNPJ, 20, 10)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        establishmentId = ((Number) JsonPath.read(response, "$.id")).longValue();
        establishmentEntity = establishmentRepository.findById(establishmentId).orElseThrow();

        Vehicle vehicle = new Vehicle();
        vehicle.setMark("Toyota");
        vehicle.setModel("Corolla");
        vehicle.setColor("Preto");
        vehicle.setPlate("ABC-1234");
        vehicle.setType("Carro");
        vehicle.setEstablishment(establishmentEntity);
        vehicleEntity = vehicleRepository.save(vehicle);
    }

    @Test
    void shouldCreateVehicleLog() throws Exception {
        LocalDateTime entryTime = LocalDateTime.of(2026, 12, 7, 10, 0);

        mockMvc.perform(post("/log")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleLogJson(establishmentId, vehicleEntity.getId(), entryTime, null)))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturnConflictWhenParkingIsFull() throws Exception {
        String fullEstablishmentResponse = mockMvc.perform(post("/establishments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(establishmentJson("98.765.432/0001-10", 0, 10)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long fullEstablishmentId = ((Number) JsonPath.read(fullEstablishmentResponse, "$.id")).longValue();
        LocalDateTime entryTime = LocalDateTime.of(2026, 12, 7, 10, 0);

        mockMvc.perform(post("/log")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleLogJson(fullEstablishmentId, vehicleEntity.getId(), entryTime, null)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Parking Full"));
    }

    @Test
    void shouldAllowCarEntryWhenMotorcycleParkingIsFull() throws Exception {
        establishmentEntity.setVacancies_motorcycles(1);
        establishmentRepository.save(establishmentEntity);

        Vehicle motorcycle = new Vehicle();
        motorcycle.setMark("Honda");
        motorcycle.setModel("Biz");
        motorcycle.setColor("Vermelha");
        motorcycle.setPlate("DEF-5678");
        motorcycle.setType("Moto");
        motorcycle.setEstablishment(establishmentEntity);
        motorcycle = vehicleRepository.save(motorcycle);

        VehicleLog motorcycleLog = new VehicleLog();
        motorcycleLog.setEstablishment(establishmentEntity);
        motorcycleLog.setVehicle(motorcycle);
        motorcycleLog.setEntryTime(LocalDateTime.of(2026, 12, 7, 9, 0));
        vehicleLogRepository.save(motorcycleLog);

        LocalDateTime carEntryTime = LocalDateTime.of(2026, 12, 7, 10, 0);
        mockMvc.perform(post("/log")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleLogJson(
                                establishmentId, vehicleEntity.getId(), carEntryTime, null)))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldUpdateExitTime() throws Exception {
        LocalDateTime entryTime = LocalDateTime.of(2026, 12, 7, 10, 0);
        LocalDateTime exitTime = LocalDateTime.of(2026, 12, 7, 12, 30);

        VehicleLog log = new VehicleLog();
        log.setEstablishment(establishmentEntity);
        log.setVehicle(vehicleEntity);
        log.setEntryTime(entryTime);
        VehicleLog savedLog = vehicleLogRepository.save(log);

        mockMvc.perform(put("/log/{id}", savedLog.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleLogJson(establishmentId, vehicleEntity.getId(), entryTime, exitTime)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedLog.getId()))
                .andExpect(jsonPath("$.exitTime").exists());
    }

    @Test
    void shouldReturnNotModifiedWhenExitTimeIsBeforeEntryTime() throws Exception {
        LocalDateTime entryTime = LocalDateTime.of(2026, 12, 7, 10, 0);
        LocalDateTime invalidExitTime = LocalDateTime.of(2026, 12, 7, 9, 0);

        VehicleLog log = new VehicleLog();
        log.setEstablishment(establishmentEntity);
        log.setVehicle(vehicleEntity);
        log.setEntryTime(entryTime);
        VehicleLog savedLog = vehicleLogRepository.save(log);

        mockMvc.perform(put("/log/{id}", savedLog.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleLogJson(establishmentId, vehicleEntity.getId(), entryTime, invalidExitTime)))
                .andExpect(status().isNotModified());
    }
}
