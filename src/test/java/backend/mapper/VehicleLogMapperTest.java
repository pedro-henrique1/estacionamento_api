package backend.mapper;

import backend.apiestacionamento.dto.VehicleLogRecord;
import backend.apiestacionamento.dto.mapper.VehicleLogMapper;
import backend.apiestacionamento.model.Establishment;
import backend.apiestacionamento.model.Vehicle;
import backend.apiestacionamento.model.VehicleLog;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class VehicleLogMapperTest {

    private final VehicleLogMapper mapper = Mappers.getMapper(VehicleLogMapper.class);

    private VehicleLogRecord vehicleLogRecord() {
        return new VehicleLogRecord(
                10L, 2L, 3L,
                LocalDateTime.of(2026, 12, 7, 10, 0),
                LocalDateTime.of(2026, 12, 7, 12, 0));
    }

    private VehicleLog vehicleLog() {
        var establishment = new Establishment();
        establishment.setId(2L);
        var vehicle = new Vehicle();
        vehicle.setId(3L);

        var vehicleLog = new VehicleLog();
        vehicleLog.setId(10L);
        vehicleLog.setEstablishment(establishment);
        vehicleLog.setVehicle(vehicle);
        vehicleLog.setEntryTime(LocalDateTime.of(2026, 12, 7, 10, 0));
        vehicleLog.setExitTime(LocalDateTime.of(2026, 12, 7, 12, 0));
        return vehicleLog;
    }

    @Test
    void shouldMapEntityToRecordIncludingRelatedIds() {
        var result = mapper.vehicleToDto(vehicleLog());

        assertEquals(vehicleLogRecord(), result);
    }

    @Test
    void shouldMapRecordToEntityIncludingRelatedIds() {
        var record = vehicleLogRecord();

        var entity = mapper.ToEntityVehicleLog(record);

        assertEquals(record.id(), entity.getId());
        assertEquals(record.establishment(), entity.getEstablishment().getId());
        assertEquals(record.vehicle(), entity.getVehicle().getId());
        assertEquals(record.entryTime(), entity.getEntryTime());
        assertEquals(record.exitTime(), entity.getExitTime());
    }

    @Test
    void shouldHandleNullInputAndNullRelatedIds() {
        assertNull(mapper.ToEntityVehicleLog(null));
        assertNull(mapper.vehicleToDto(null));

        var record = new VehicleLogRecord(10L, null, null, null, null);
        var entity = mapper.ToEntityVehicleLog(record);
        assertNull(entity.getEstablishment());
        assertNull(entity.getVehicle());

        var vehicleLog = new VehicleLog();
        var result = mapper.vehicleToDto(vehicleLog);
        assertNull(result.establishment());
        assertNull(result.vehicle());
    }
}
