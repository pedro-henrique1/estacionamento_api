package backend.mapper;

import backend.apiestacionamento.dto.EstablishmentRecord;
import backend.apiestacionamento.dto.mapper.EstablishmentMapper;
import backend.apiestacionamento.model.Establishment;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EstablishmentMapperTest {

    private final EstablishmentMapper mapper = Mappers.getMapper(EstablishmentMapper.class);

    private EstablishmentRecord establishmentRecord(Long id) {
        return new EstablishmentRecord(
                id, "Estacionamento Central", "12.345.678/0001-90",
                "(31) 99999-9999", 10, 20, null, null);
    }

    @Test
    void shouldMapRecordToEntity() {
        var record = establishmentRecord(1L);

        var entity = mapper.ToEntityEstablishment(record);

        assertEquals(record.id(), entity.getId());
        assertEquals(record.name(), entity.getName());
        assertEquals(record.cnpj(), entity.getCnpj());
        assertEquals(record.phone(), entity.getPhone());
        assertEquals(record.vacancies_motorcycles(), entity.getVacancies_motorcycles());
        assertEquals(record.vacancies_car(), entity.getVacancies_car());
    }

    @Test
    void shouldMapEntityToRecord() {
        var entity = new Establishment();
        entity.setId(1L);
        entity.setName("Estacionamento Central");
        entity.setCnpj("12.345.678/0001-90");
        entity.setPhone("(31) 99999-9999");
        entity.setVacancies_motorcycles(10);
        entity.setVacancies_car(20);

        var result = mapper.establishmentToDTO(entity);

        assertEquals(establishmentRecord(1L), result);
    }

    @Test
    void shouldUpdateEntityFromRecord() {
        var entity = new Establishment();
        entity.setId(2L);
        entity.setName("Nome antigo");
        entity.setCnpj("00.000.000/0000-00");
        entity.setPhone("(31) 00000-0000");
        entity.setVacancies_motorcycles(1);
        entity.setVacancies_car(2);
        var record = establishmentRecord(1L);

        mapper.updateEstablishment(record, entity);

        assertEquals(record.id(), entity.getId());
        assertEquals(record.name(), entity.getName());
        assertEquals(record.cnpj(), entity.getCnpj());
        assertEquals(record.phone(), entity.getPhone());
        assertEquals(record.vacancies_motorcycles(), entity.getVacancies_motorcycles());
        assertEquals(record.vacancies_car(), entity.getVacancies_car());
    }

    @Test
    void shouldReturnNullWhenMappingNullInput() {
        assertNull(mapper.ToEntityEstablishment(null));
        assertNull(mapper.establishmentToDTO(null));
    }
}
