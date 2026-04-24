package com.duoc.paciente.test.Dto;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class HospitalExternoDto {
    private Long id;
    private String nombre;
    private String direccion;
}