package com.duoc.paciente.test.Service;

import com.duoc.paciente.test.Dto.HospitalExternoDto;
import com.duoc.paciente.test.Dto.PacienteDto;
import com.duoc.paciente.test.Model.Paciente;
import com.duoc.paciente.test.Repository.Pacienterepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class Pacienteservice {

    private final Pacienterepository repository;
    private final HospitalExternoService hospitalExternoService;

    public Pacienteservice(Pacienterepository repository, HospitalExternoService hospitalExternoService) {
        this.repository = repository;
        this.hospitalExternoService = hospitalExternoService;
    }

    public PacienteDto save(PacienteDto dto) {
        // 1. Guardamos en la base de datos de Pacientes
        Paciente p = repository.save(Paciente.builder()
                .nombre(dto.getNombre())
                .email(dto.getEmail())
                .hospitalId(dto.getHospitalId())
                .build());

        // 2. LLAMADA AL OTRO MICROSERVICIO: Traemos los datos del hospital
        HospitalExternoDto h = hospitalExternoService.obtenerHospitalSync(p.getHospitalId());

        // 3. Devolvemos el DTO con el ID generado y el objeto Hospital lleno
        return PacienteDto.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .email(p.getEmail())
                .hospitalId(p.getHospitalId())
                .hospital(h) // Aquí ya no será null, traerá nombre, dirección, etc.
                .build();
    }

    public List<PacienteDto> getAll() {
        return repository.findAll().stream().map(p -> {
            // 1. Por cada paciente, vamos a buscar su hospital al otro microservicio
            HospitalExternoDto h = null;
            try {
                h = hospitalExternoService.obtenerHospitalSync(p.getHospitalId());
            } catch (Exception e) {
                // Si el servicio de hospitales está caído, imprimimos el error y h sigue siendo null
                System.err.println("No se pudo obtener el hospital para el ID: " + p.getHospitalId());
            }

            // 2. Construimos el DTO con la info combinada
            return PacienteDto.builder()
                    .id(p.getId())
                    .nombre(p.getNombre())
                    .email(p.getEmail())
                    .hospitalId(p.getHospitalId())
                    .hospital(h) // <--- ¡Aquí es donde se llena el null!
                    .build();
        }).collect(Collectors.toList());
    }
    public PacienteDto getById(Long id) {
        Paciente p = repository.findById(id).orElseThrow();
        HospitalExternoDto h = hospitalExternoService.obtenerHospitalSync(p.getHospitalId());
        return PacienteDto.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .email(p.getEmail())
                .hospitalId(p.getHospitalId())
                .hospital(h)
                .build();
    }

    public PacienteDto update(Long id, PacienteDto dto) {
        Paciente p = repository.findById(id).orElseThrow();
        p.setNombre(dto.getNombre());
        p.setEmail(dto.getEmail());
        p.setHospitalId(dto.getHospitalId());
        repository.save(p);
        return dto;
    }

    public boolean delete(Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }


}