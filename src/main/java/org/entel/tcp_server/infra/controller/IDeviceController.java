package org.entel.tcp_server.infra.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.entel.tcp_server.app.port.input.controller.DeviceController;
import org.entel.tcp_server.app.port.output.DeviceService;
import org.entel.tcp_server.domain.dto.CreateDeviceDTO;
import org.entel.tcp_server.domain.dto.UpdateDeviceDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.net.URI;

import static org.entel.tcp_server.app.constants.api.ApiManager.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1 + "device")
@AllArgsConstructor
@Tag(name = "Device API", description = "Operaciones relacionadas con dispositivos")
public class IDeviceController implements DeviceController {

    private final DeviceService deviceService;

    @Override
    @PostMapping
    @Operation(summary = "Crear un dispositivo", description = "Crea un nuevo dispositivo en el sistema.")
    public ResponseEntity<Void> create(@Valid @RequestBody CreateDeviceDTO deviceDTO) {
        return ResponseEntity.created(URI.create(API_VERSION_V1 + deviceService.create(deviceDTO).getId())).build();
    }

    @Override
    @PutMapping("/imei/{imei}")
    @Operation(summary = "Actualizar un dispositivo", description = "Actualiza un dispositivo existente por su IMEI.")
    public ResponseEntity<Void> update(@Valid @RequestBody UpdateDeviceDTO deviceDTO,
                                       @PathVariable("imei") String imei) {
        deviceService.update(deviceDTO, imei);
        return ResponseEntity.noContent().build();
    }

    @Override
    @DeleteMapping("/imei/{imei}")
    @Operation(summary = "Eliminar un dispositivo", description = "Elimina un dispositivo existente por su IMEI.")
    public ResponseEntity<Void> delete(@PathVariable String imei) {
        deviceService.delete(imei);
        return ResponseEntity.ok().build();
    }
}
