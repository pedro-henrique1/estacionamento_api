package backend.service;

import backend.apiestacionamento.dto.VehicleLogRecord;
import backend.apiestacionamento.dto.mapper.VehicleLogMapper;
import backend.apiestacionamento.exception.ParkingFullException;
import backend.apiestacionamento.model.Vehicle;
import backend.apiestacionamento.model.VehicleLog;
import backend.apiestacionamento.repository.VehicleLogRepository;
import backend.apiestacionamento.repository.VehicleRepository;
import backend.apiestacionamento.service.EstablishmentService;
import backend.apiestacionamento.service.VehicleLogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleLogServiceTest {

    @Mock
    private VehicleLogRepository vehicleLogRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private VehicleLogMapper vehicleLogMapper;

    @Mock
    private EstablishmentService establishmentService;

    @InjectMocks
    private VehicleLogService vehicleLogService;

    private VehicleLogRecord vehicleLogRecord(LocalDateTime exitTime) {
        return new VehicleLogRecord(10L, 1L, 2L,
                LocalDateTime.of(2026, 12, 7, 10, 0), exitTime);
    }

    private Vehicle vehicle(String type) {
        var vehicle = new Vehicle();
        vehicle.setType(type);
        return vehicle;
    }

    @Test
    void shouldSaveVehicleLogWhenParkingHasSpace() {
        var input = vehicleLogRecord(null);
        var entity = new VehicleLog();
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(vehicle("Carro")));
        when(establishmentService.isCarParkingFull(1L)).thenReturn(false);
        when(vehicleLogMapper.ToEntityVehicleLog(input)).thenReturn(entity);

        var response = vehicleLogService.save(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(vehicleLogRepository).save(entity);
    }

    @Test
    void shouldThrowWhenCarParkingIsFull() {
        var input = vehicleLogRecord(null);
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(vehicle("Carro")));
        when(establishmentService.isCarParkingFull(1L)).thenReturn(true);

        var exception = assertThrows(ParkingFullException.class,
                () -> vehicleLogService.save(input));

        assertEquals("Parking Full", exception.getMessage());
        verifyNoInteractions(vehicleLogRepository, vehicleLogMapper);
    }

    @Test
    void shouldThrowWhenMotorcycleParkingIsFull() {
        var input = vehicleLogRecord(null);
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(vehicle("Moto")));
        when(establishmentService.isMotorcycleParkingFull(1L)).thenReturn(true);

        var exception = assertThrows(ParkingFullException.class,
                () -> vehicleLogService.save(input));

        assertEquals("Parking Full", exception.getMessage());
        verifyNoInteractions(vehicleLogRepository, vehicleLogMapper);
    }

    @Test
    void shouldAllowCarWhenMotorcycleParkingIsFull() {
        var input = vehicleLogRecord(null);
        var entity = new VehicleLog();
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(vehicle("Carro")));
        when(establishmentService.isCarParkingFull(1L)).thenReturn(false);
        when(vehicleLogMapper.ToEntityVehicleLog(input)).thenReturn(entity);

        var response = vehicleLogService.save(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(establishmentService).isCarParkingFull(1L);
        verify(vehicleLogRepository).save(entity);
    }

    @Test
    void shouldReturnNotModifiedWhenExitTimeIsBeforeEntryTime() {
        var entity = new VehicleLog();
        entity.setEntryTime(LocalDateTime.of(2026, 12, 7, 10, 0));
        var input = vehicleLogRecord(LocalDateTime.of(2026, 12, 7, 9, 0));
        when(vehicleLogRepository.findById(10L)).thenReturn(Optional.of(entity));

        var response = vehicleLogService.exitTime(input, 10L);

        assertEquals(HttpStatus.NOT_MODIFIED, response.getStatusCode());
        verify(vehicleLogRepository).findById(10L);
    }

    @Test
    void shouldUpdateExitTimeAndReturnDto() {
        var entity = new VehicleLog();
        entity.setEntryTime(LocalDateTime.of(2026, 12, 7, 10, 0));
        var exitTime = LocalDateTime.of(2026, 12, 7, 12, 0);
        var input = vehicleLogRecord(exitTime);
        var expected = vehicleLogRecord(exitTime);
        when(vehicleLogRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(vehicleLogMapper.vehicleToDto(entity)).thenReturn(expected);

        var response = vehicleLogService.exitTime(input, 10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        assertEquals(exitTime, entity.getExitTime());
        verify(vehicleLogRepository).save(entity);
    }

    @Test
    void shouldAllowExitTimeEqualToEntryTime() {
        var entryTime = LocalDateTime.of(2026, 12, 7, 10, 0);
        var entity = new VehicleLog();
        entity.setEntryTime(entryTime);
        var input = vehicleLogRecord(entryTime);
        var expected = vehicleLogRecord(entryTime);
        when(vehicleLogRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(vehicleLogMapper.vehicleToDto(entity)).thenReturn(expected);

        var response = vehicleLogService.exitTime(input, 10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(vehicleLogRepository).save(entity);
    }

    @Test
    void shouldThrowWhenVehicleLogDoesNotExist() {
        when(vehicleLogRepository.findById(10L)).thenReturn(Optional.empty());

        var exception = assertThrows(
                RuntimeException.class,
                () -> vehicleLogService.exitTime(vehicleLogRecord(
                        LocalDateTime.of(2026, 12, 7, 12, 0)), 10L));

        assertEquals("vehicle not found", exception.getMessage());
    }
}
