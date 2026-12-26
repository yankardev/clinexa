package pe.clinexa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Punto de entrada de la API. Spring busca componentes en pe.clinexa y sus subpaquetes.
@SpringBootApplication
public class ClinexaApplication {
    public static void main(String[] args) {
        SpringApplication.run(ClinexaApplication.class, args);
    }
}
