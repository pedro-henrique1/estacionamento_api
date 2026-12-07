package backend.service;

import backend.apiestacionamento.dto.VehicleRecord;
import backend.apiestacionamento.dto.mapper.VehicleMapper;
import backend.apiestacionamento.model.Vehicle;
import backend.apiestacionamento.repository.VehicleRepository;
import backend.apiestacionamento.service.VehicleService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private VehicleMapper vehicleMapper;

    @InjectMocks
    private VehicleService vehicleService;

    private VehicleRecord vehicleRecord(Long id) {
        return new VehicleRecord(
                id, "Toyota", "Corolla", "Prata", "ABC1D23",
                "Carro", 1L, null, null);
    }

    @Test
    void shouldSaveVehicleAndReturnDto() {
        var input = vehicleRecord(null);
        var entity = new Vehicle();
        var expected = vehicleRecord(10L);

        when(vehicleMapper.ToEntityVehicle(input)).thenReturn(entity);
        when(vehicleRepository.save(entity)).thenReturn(entity);
        when(vehicleMapper.vehicleToDto(entity)).thenReturn(expected);

        var response = vehicleService.saveVehicle(input);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(vehicleRepository).save(entity);
    }

    @Test
    void shouldReturnBadRequestWhenSavingNullVehicle() {
        var response = vehicleService.saveVehicle(null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(vehicleRepository, vehicleMapper);
    }

    @Test
    void shouldUpdateExistingVehicle() {
        var input = vehicleRecord(10L);
        var entity = new Vehicle();
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(entity));

        vehicleService.updateVehicle(input);

        verify(vehicleMapper).updateVehicle(input, entity);
        verify(vehicleRepository).save(entity);
    }

    @Test
    void shouldThrowWhenUpdatingMissingVehicle() {
        when(vehicleRepository.findById(10L)).thenReturn(Optional.empty());

        var exception = assertThrows(
                RuntimeException.class,
                () -> vehicleService.updateVehicle(vehicleRecord(10L)));

        assertEquals("vehicle not found", exception.getMessage());
        verifyNoInteractions(vehicleMapper);
    }

    @Test
    void shouldDeleteExistingVehicle() {
        var entity = new Vehicle();
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(entity));

        vehicleService.deleteVehicle(10L);

        verify(vehicleRepository).delete(entity);
    }

    @Test
    void shouldThrowWhenDeletingMissingVehicle() {
        when(vehicleRepository.findById(10L)).thenReturn(Optional.empty());

        var exception = assertThrows(
                RuntimeException.class,
                () -> vehicleService.deleteVehicle(10L));

        assertEquals("vehicle not found", exception.getMessage());
        verifyNoInteractions(vehicleMapper);
    }

    @Test
    void shouldReturnAllVehicles() {
        var firstEntity = new Vehicle();
        var secondEntity = new Vehicle();
        var firstDto = vehicleRecord(10L);
        var secondDto = vehicleRecord(11L);
        when(vehicleRepository.findAll()).thenReturn(List.of(firstEntity, secondEntity));
        when(vehicleMapper.vehicleToDto(firstEntity)).thenReturn(firstDto);
        when(vehicleMapper.vehicleToDto(secondEntity)).thenReturn(secondDto);

        var response = vehicleService.findAllVehicles();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(firstDto, secondDto), response.getBody());
    }

    @Test
    void shouldReturnVehicleById() {
        var entity = new Vehicle();
        var expected = vehicleRecord(10L);
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(vehicleMapper.vehicleToDto(entity)).thenReturn(expected);

        var response = vehicleService.findVehicleById(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    @Test
    void shouldThrowWhenFindingMissingVehicleById() {
        when(vehicleRepository.findById(10L)).thenReturn(Optional.empty());

        var exception = assertThrows(
                RuntimeException.class,
                () -> vehicleService.findVehicleById(10L));

        assertEquals("vehicle not found", exception.getMessage());
        verifyNoInteractions(vehicleMapper);
    }
}
