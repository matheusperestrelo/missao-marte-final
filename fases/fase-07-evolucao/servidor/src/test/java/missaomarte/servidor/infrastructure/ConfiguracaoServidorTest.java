package missaomarte.servidor.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

class ConfiguracaoServidorTest {

    /**
     * Carrega o application.properties de src/main (o de src/test o esconde no classpath),
     * sem as variáveis de ambiente do sistema.
     */
    private static ConfigurableEnvironment ambiente(Map<String, Object> informadas) {
        Map<String, Object> variaveis = new HashMap<>(informadas);
        variaveis.put("spring.config.location", "file:src/main/resources/application.properties");
        ConfigurableEnvironment env = new StandardEnvironment();
        env.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        env.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        env.getPropertySources().addFirst(new MapPropertySource("variaveis", variaveis));
        ConfigDataEnvironmentPostProcessor.applyTo(env);
        return env;
    }

    @Test
    void r8_1_enderecoPadraoEhLoopback() {
        assertEquals("127.0.0.1", ambiente(Map.of()).getProperty("server.address"));
    }

    @Test
    void r8_1_portaPadraoEh8080() {
        assertEquals("8080", ambiente(Map.of()).getProperty("server.port"));
    }

    @Test
    void r8_1_enderecoEPortaVemDasVariaveisDeAmbiente() {
        ConfigurableEnvironment env = ambiente(Map.of("SERVER_ADDRESS", "0.0.0.0", "SERVER_PORT", "9090"));

        assertEquals("0.0.0.0", env.getProperty("server.address"));
        assertEquals("9090", env.getProperty("server.port"));
    }

    @Test
    void r8_3_encerramentoGracioso() {
        ConfigurableEnvironment env = ambiente(Map.of());

        assertEquals("graceful", env.getProperty("server.shutdown"));
        assertEquals("20s", env.getProperty("spring.lifecycle.timeout-per-shutdown-phase"));
    }
}
