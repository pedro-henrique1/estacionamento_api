package backend.mapper;

import backend.apiestacionamento.dto.VehicleRecord;
import backend.apiestacionamento.dto.mapper.VehicleMapper;
import backend.apiestacionamento.model.Establishment;
import backend.apiestacionamento.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class VehicleMapperTest {

    private final VehicleMapper mapper = Mappers.getMapper(VehicleMapper.class);

    private VehicleRecord vehicleRecord(Long id) {
        return new VehicleRecord(
                id, "Toyota", "Corolla", "Prata", "ABC1D23",
                "Carro", 2L, null, null);
    }

    private Vehicle vehicle() {
        var establishment = new Establishment();
        establishment.setId(2L);

        var vehicle = new Vehicle();
        vehicle.setId(10L);
        vehicle.setMark("Toyota");
        vehicle.setModel("Corolla");
        vehicle.setColor("Prata");
        vehicle.setPlate("ABC1D23");
        vehicle.setType("Carro");
        vehicle.setEstablishment(establishment);
        return vehicle;
    }

    @Test
    void shouldMapEntityToRecordIncludingEstablishmentId() {
        var result = mapper.vehicleToDto(vehicle());

        assertEquals(vehicleRecord(10L), result);
    }

    @Test
    void shouldMapRecordToEntityIgnoringRecordId() {
        var record = vehicleRecord(10L);

        var entity = mapper.ToEntityVehicle(record);

        assertNull(entity.getId());
        assertEquals(record.mark(), entity.getMark());
        assertEquals(record.model(), entity.getModel());
        assertEquals(record.color(), entity.getColor());
        assertEquals(record.plate(), entity.getPlate());
        assertEquals(record.type(), entity.getType());
        assertEquals(record.establishment(), entity.getEstablishment().getId());
    }

    @Test
    void shouldUpdateEntityFromRecord() {
        var entity = vehicle();
        var record = new VehicleRecord(
                20L, "Honda", "Civic", "Preto", "DEF4G56",
                "Carro", 3L, null, null);

        mapper.updateVehicle(record, entity);

        assertEquals(record.id(), entity.getId());
        assertEquals(record.mark(), entity.getMark());
        assertEquals(record.model(), entity.getModel());
        assertEquals(record.color(), entity.getColor());
        assertEquals(record.plate(), entity.getPlate());
        assertEquals(record.type(), entity.getType());
        assertEquals(record.establishment(), entity.getEstablishment().getId());
    }

    @Test
    void shouldHandleNullInputAndNullEstablishment() {
        assertNull(mapper.ToEntityVehicle(null));
        assertNull(mapper.vehicleToDto(null));

        var record = new VehicleRecord(
                null, "Toyota", "Corolla", "Prata", "ABC1D23",
                "Carro", null, null, null);
        assertNull(mapper.ToEntityVehicle(record).getEstablishment());

        var entity = new Vehicle();
        assertNull(mapper.vehicleToDto(entity).establishment());
    }
}
