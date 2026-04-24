package com.duoc.paciente.test.Service;

import com.duoc.paciente.test.Dto.HospitalExternoDto;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class HospitalExternoService {

    private final WebClient webClient;

    // Spring inyectará el Bean que creamos en WebclientConfig
    public HospitalExternoService(WebClient hospitalWebClient) {
        this.webClient = hospitalWebClient;
    }

    public HospitalExternoDto obtenerHospitalSync(Long id) {
        try {
            return webClient.get()
                    .uri("/hospitals/{id}", id)
                    .retrieve()
                    .bodyToMono(HospitalExternoDto.class)
                    .block(); // Esto hace la magia de esperar la respuesta del puerto 8081
        } catch (Exception e) {
            System.err.println("Error llamando a Hospitales: " + e.getMessage());
            return null;
        }
    }
}