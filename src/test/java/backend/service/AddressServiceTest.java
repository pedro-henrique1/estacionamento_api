package backend.service;

import backend.apiestacionamento.dto.AddresseRecord;
import backend.apiestacionamento.dto.mapper.AddresseMappper;
import backend.apiestacionamento.model.Addresses;
import backend.apiestacionamento.repository.AddressesRepository;
import backend.apiestacionamento.service.AddressService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

    @Mock
    private AddressesRepository addressesRepository;

    @Mock
    private AddresseMappper addresseMappper;

    @InjectMocks
    private AddressService addressService;

    private AddresseRecord addressRecord(Integer id) {
        return new AddresseRecord(
                id, 100, "Sala 1", "Rua Central", "Centro",
                "Belo Horizonte", "MG", "30000-000", "Brasil",
                1L, null, null);
    }

    @Test
    void shouldCreateAddressAndReturnDto() {
        var input = addressRecord(null);
        var entity = new Addresses();
        var expected = addressRecord(10);
        when(addresseMappper.ToEntityAddresses(input)).thenReturn(entity);
        when(addresseMappper.AddressesToDto(entity)).thenReturn(expected);

        var result = addressService.createAddress(input);

        assertEquals(expected, result);
        verify(addressesRepository).save(entity);
    }

    @Test
    void shouldUpdateExistingAddress() {
        var input = addressRecord(10);
        var entity = new Addresses();
        when(addressesRepository.findById(10)).thenReturn(Optional.of(entity));

        addressService.updateAddress(input);

        verify(addresseMappper).updateAddressesFromDto(input, entity);
        verify(addressesRepository).save(entity);
    }

    @Test
    void shouldThrowWhenUpdatingMissingAddress() {
        when(addressesRepository.findById(10)).thenReturn(Optional.empty());

        var exception = assertThrows(
                RuntimeException.class,
                () -> addressService.updateAddress(addressRecord(10)));

        assertEquals("error", exception.getMessage());
    }

    @Test
    void shouldReturnAddressById() {
        var entity = new Addresses();
        var expected = addressRecord(10);
        when(addressesRepository.findById(10)).thenReturn(Optional.of(entity));
        when(addresseMappper.AddressesToDto(entity)).thenReturn(expected);

        var result = addressService.getAddressById(10);

        assertEquals(expected, result);
    }

    @Test
    void shouldThrowWhenFindingMissingAddressById() {
        when(addressesRepository.findById(10)).thenReturn(Optional.empty());

        var exception = assertThrows(
                RuntimeException.class,
                () -> addressService.getAddressById(10));

        assertEquals("address not found", exception.getMessage());
    }

    @Test
    void shouldReturnAllAddresses() {
        var firstEntity = new Addresses();
        var secondEntity = new Addresses();
        var firstDto = addressRecord(10);
        var secondDto = addressRecord(11);
        when(addressesRepository.findAll()).thenReturn(List.of(firstEntity, secondEntity));
        when(addresseMappper.AddressesToDto(firstEntity)).thenReturn(firstDto);
        when(addresseMappper.AddressesToDto(secondEntity)).thenReturn(secondDto);

        var result = addressService.getAllAddresses();

        assertEquals(List.of(firstDto, secondDto), result);
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoAddresses() {
        when(addressesRepository.findAll()).thenReturn(List.of());

        var result = addressService.getAllAddresses();

        assertEquals(List.of(), result);
    }

    @Test
    void shouldDeleteAddressById() {
        addressService.deleteAddressById(10);

        verify(addressesRepository).deleteById(10);
    }
}
