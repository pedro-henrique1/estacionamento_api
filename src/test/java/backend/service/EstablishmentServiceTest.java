package backend.service;

import backend.apiestacionamento.dto.EstablishmentRecord;
import backend.apiestacionamento.dto.mapper.EstablishmentMapper;
import backend.apiestacionamento.exception.EstablishmentCreationException;
import backend.apiestacionamento.exception.EstablishmentNotFoundException;
import backend.apiestacionamento.model.Establishment;
import backend.apiestacionamento.repository.EstablishmentRepository;
import backend.apiestacionamento.repository.VehicleLogRepository;
import backend.apiestacionamento.service.EstablishmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstablishmentServiceTest {

    @Mock
    private EstablishmentRepository establishmentRepository;

    @Mock
    private EstablishmentMapper establishmentMapper;

    @Mock
    private VehicleLogRepository vehicleLogRepository;

    @InjectMocks
    private EstablishmentService establishmentService;

    private EstablishmentRecord establishmentRecord(Long id) {
        return new EstablishmentRecord(
                id, "Estacionamento Central", "12.345.678/0001-90",
                "(31) 99999-9999", 10, 20, null, null);
    }

    private Establishment establishment(int motorcycleVacancies, int carVacancies) {
        var establishment = new Establishment();
        establishment.setVacancies_motorcycles(motorcycleVacancies);
        establishment.setVacancies_car(carVacancies);
        return establishment;
    }

    @Test
    void shouldCreateEstablishmentAndReturnDto() {
        var input = establishmentRecord(null);
        var entity = new Establishment();
        var savedEntity = establishment(10, 20);
        var expected = establishmentRecord(10L);
        when(establishmentRepository.existsByCnpj(input.cnpj())).thenReturn(false);
        when(establishmentMapper.ToEntityEstablishment(input)).thenReturn(entity);
        when(establishmentRepository.save(entity)).thenReturn(savedEntity);
        when(establishmentMapper.establishmentToDTO(savedEntity)).thenReturn(expected);

        var result = establishmentService.creatEstablishment(input);

        assertEquals(expected, result);
        verify(establishmentRepository).existsByCnpj(input.cnpj());
        verify(establishmentRepository).save(entity);
    }

    @Test
    void shouldThrowEstablishmentCreationExceptionWhenInputIsNull() {
        assertThrows(
                EstablishmentCreationException.class,
                () -> establishmentService.creatEstablishment(null));
        verifyNoInteractions(establishmentRepository, establishmentMapper);
    }

    @Test
    void shouldThrowEstablishmentCreationExceptionWhenCnpjAlreadyExists() {
        var input = establishmentRecord(null);
        when(establishmentRepository.existsByCnpj(input.cnpj())).thenReturn(true);

        assertThrows(
                EstablishmentCreationException.class,
                () -> establishmentService.creatEstablishment(input));

        verify(establishmentRepository).existsByCnpj(input.cnpj());
        verifyNoInteractions(establishmentMapper);
    }

    @Test
    void shouldReturnAllEstablishments() {
        var firstEntity = new Establishment();
        var secondEntity = new Establishment();
        var firstDto = establishmentRecord(10L);
        var secondDto = establishmentRecord(11L);
        when(establishmentRepository.findAll()).thenReturn(List.of(firstEntity, secondEntity));
        when(establishmentMapper.establishmentToDTO(firstEntity)).thenReturn(firstDto);
        when(establishmentMapper.establishmentToDTO(secondEntity)).thenReturn(secondDto);

        var result = establishmentService.getAllEstablishments();

        assertEquals(List.of(firstDto, secondDto), result);
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoEstablishments() {
        when(establishmentRepository.findAll()).thenReturn(List.of());

        var result = establishmentService.getAllEstablishments();

        assertEquals(List.of(), result);
    }

    @Test
    void shouldReturnEstablishmentById() {
        var entity = new Establishment();
        var expected = establishmentRecord(10L);
        when(establishmentRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(establishmentMapper.establishmentToDTO(entity)).thenReturn(expected);

        var result = establishmentService.getEstablishmentById(10L);

        assertEquals(expected, result);
    }

    @Test
    void shouldThrowWhenFindingMissingEstablishment() {
        when(establishmentRepository.findById(10L)).thenReturn(Optional.empty());

        var exception = assertThrows(
                EstablishmentNotFoundException.class,
                () -> establishmentService.getEstablishmentById(10L));

        assertEquals("Estabelecimento não encontrado: 10", exception.getMessage());
    }

    @Test
    void shouldUpdateExistingEstablishment() {
        var input = establishmentRecord(10L);
        var entity = new Establishment();
        when(establishmentRepository.findById(10L)).thenReturn(Optional.of(entity));

        establishmentService.updateEstablishment(input);

        verify(establishmentMapper).updateEstablishment(input, entity);
        verify(establishmentRepository).save(entity);
    }

    @Test
    void shouldThrowWhenUpdatingMissingEstablishment() {
        when(establishmentRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(
                EstablishmentNotFoundException.class,
                () -> establishmentService.updateEstablishment(establishmentRecord(10L)));
    }

    @Test
    void shouldDeleteEstablishmentAndReturnNoContent() {
        var response = establishmentService.deleteEstablishmentById(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(establishmentRepository).deleteById(10L);
    }

    @Test
    void shouldReportCarParkingFullWhenAllSpacesAreOccupied() {
        var entity = establishment(10, 2);
        when(establishmentRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(vehicleLogRepository.countActiveVehiclesByType(10L, "Carro")).thenReturn(2);

        assertTrue(establishmentService.isCarParkingFull(10L));
    }

    @Test
    void shouldReportCarParkingAvailableWhenSpacesRemain() {
        var entity = establishment(10, 2);
        when(establishmentRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(vehicleLogRepository.countActiveVehiclesByType(10L, "Carro")).thenReturn(1);

        assertFalse(establishmentService.isCarParkingFull(10L));
    }

    @Test
    void shouldFailWhenCheckingCarParkingForMissingEstablishment() {
        when(establishmentRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(
                AssertionError.class,
                () -> establishmentService.isCarParkingFull(10L));
    }

    @Test
    void shouldReportMotorcycleParkingFullWhenAllSpacesAreOccupied() {
        var entity = establishment(2, 10);
        when(establishmentRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(vehicleLogRepository.countActiveVehiclesByType(10L, "Moto")).thenReturn(2);

        assertTrue(establishmentService.isMotorcycleParkingFull(10L));
    }

    @Test
    void shouldReportMotorcycleParkingAvailableWhenSpacesRemain() {
        var entity = establishment(2, 10);
        when(establishmentRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(vehicleLogRepository.countActiveVehiclesByType(10L, "Moto")).thenReturn(1);

        assertFalse(establishmentService.isMotorcycleParkingFull(10L));
    }

    @Test
    void shouldThrowWhenCheckingMotorcycleParkingForMissingEstablishment() {
        when(establishmentRepository.findById(10L)).thenReturn(Optional.empty());

        var exception = assertThrows(
                RuntimeException.class,
                () -> establishmentService.isMotorcycleParkingFull(10L));

        assertEquals("Establishment not found", exception.getMessage());
    }
}
