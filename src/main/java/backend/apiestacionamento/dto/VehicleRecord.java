package backend.apiestacionamento.dto;


import java.time.LocalDateTime;

public record VehicleRecord(
        Long id,
        String mark,
        String model,
        String color,
        String plate,
        String type,
        Long establishment,
        LocalDateTime created_at,
        LocalDateTime updated_at
        ) {
}
