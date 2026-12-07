package backend.mapper;

import backend.apiestacionamento.dto.AddresseRecord;
import backend.apiestacionamento.dto.mapper.AddresseMappper;
import backend.apiestacionamento.model.Addresses;
import backend.apiestacionamento.model.Establishment;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AddresseMappperTest {

    private final AddresseMappper mapper = Mappers.getMapper(AddresseMappper.class);

    private AddresseRecord addressRecord(Integer id) {
        return new AddresseRecord(
                id, 100, "Sala 1", "Rua Central", "Centro",
                "Belo Horizonte", "MG", "30000-000", "Brasil", 2L,
                LocalDateTime.of(2026, 12, 7, 10, 0),
                LocalDateTime.of(2026, 12, 7, 11, 0));
    }

    @Test
    void shouldMapRecordToEntityIncludingEstablishmentId() {
        var record = addressRecord(10);

        var entity = mapper.ToEntityAddresses(record);

        assertEquals(record.id(), entity.getId());
        assertEquals(record.number(), entity.getNumber());
        assertEquals(record.complement(), entity.getComplement());
        assertEquals(record.street(), entity.getStreet());
        assertEquals(record.neighborhood(), entity.getNeighborhood());
        assertEquals(record.city(), entity.getCity());
        assertEquals(record.state(), entity.getState());
        assertEquals(record.postal_code(), entity.getPostal_code());
        assertEquals(record.country(), entity.getCountry());
        assertEquals(record.establishment(), entity.getEstablishment().getId());
        assertEquals(record.createdAt(), entity.getCreatedAt());
        assertEquals(record.updatedAt(), entity.getUpdatedAt());
    }

    @Test
    void shouldMapEntityToRecordIncludingEstablishmentId() {
        var entity = mapper.ToEntityAddresses(addressRecord(10));

        var result = mapper.AddressesToDto(entity);

        assertEquals(addressRecord(10), result);
    }

    @Test
    void shouldUpdateEntityFromRecord() {
        var entity = new Addresses();
        entity.setId(1);
        entity.setStreet("Rua Antiga");
        var record = addressRecord(10);

        mapper.updateAddressesFromDto(record, entity);

        assertEquals(record.id(), entity.getId());
        assertEquals(record.street(), entity.getStreet());
        assertEquals(record.establishment(), entity.getEstablishment().getId());
        assertEquals(record.createdAt(), entity.getCreatedAt());
        assertEquals(record.updatedAt(), entity.getUpdatedAt());
    }

    @Test
    void shouldHandleNullInputAndNullEstablishment() {
        assertNull(mapper.ToEntityAddresses(null));
        assertNull(mapper.AddressesToDto(null));

        var record = new AddresseRecord(
                1, 100, "Sala 1", "Rua Central", "Centro",
                "Belo Horizonte", "MG", "30000-000", "Brasil",
                null, null, null);

        assertNull(mapper.ToEntityAddresses(record).getEstablishment());

        var entity = new Addresses();
        assertNull(mapper.AddressesToDto(entity).establishment());
    }
}
