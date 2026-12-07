package backend.integration;

import backend.apiestacionamento.ApiEstacionamentoApplication;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest(classes = ApiEstacionamentoApplication.class)
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

    @SuppressWarnings("deprecation")
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:13-alpine");

    static {
        postgres.start();
    }
}