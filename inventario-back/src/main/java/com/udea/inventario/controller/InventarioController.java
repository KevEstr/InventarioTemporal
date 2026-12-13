package com.udea.inventario.controller;

import com.udea.inventario.dto.BienDTO;
import com.udea.inventario.dto.CargaInventarioResultDTO;
import com.udea.inventario.dto.ConfirmarCruceRequest;
import com.udea.inventario.dto.HistorialBienDTO;
import com.udea.inventario.exception.BusinessException;
import com.udea.inventario.security.CurrentUser;
import com.udea.inventario.service.CustodiaService;
import com.udea.inventario.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Endpoints para cargar el inventario propio y consultar bienes e historial de custodia.
 */
@RestController
@RequestMapping("/v1/inventarios")
@Tag(name = "Inventarios", description = "Carga del inventario propio, consulta de bienes e historial")
public class InventarioController {

    private final InventarioService inventarioService;
    private final CustodiaService custodiaService;

    public InventarioController(InventarioService inventarioService,
                                CustodiaService custodiaService) {
        this.inventarioService = inventarioService;
        this.custodiaService = custodiaService;
    }

    @PostMapping(value = "/cargar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Carga o actualiza el inventario de la cuenta autenticada")
    public CargaInventarioResultDTO cargar(@RequestParam("archivo") MultipartFile archivo) {
        validarArchivo(archivo);
        try {
            return inventarioService.cargarControlBienes(
                    CurrentUser.responsableId(), archivo.getInputStream());
        } catch (IOException ex) {
            throw new BusinessException("No se pudo leer el archivo cargado", ex);
        }
    }

    @GetMapping("/buscar")
    @Operation(summary = "Busca bienes por número de inventario, descripción, serial o código activo")
    public List<BienDTO> buscar(@RequestParam("q") String termino) {
        return inventarioService.buscar(termino, CurrentUser.responsableId());
    }

    @GetMapping("/mis-bienes")
    @Operation(summary = "Lista los bienes a cargo de la cuenta autenticada")
    public List<BienDTO> misBienes() {
        return inventarioService.bienesDeResponsable(CurrentUser.responsableId());
    }

    @PostMapping("/bienes/{bienId}/tenedor")
    @Operation(summary = "Anota quién tiene físicamente un bien propio y dónde")
    public BienDTO actualizarTenedor(@PathVariable Long bienId,
                                     @RequestBody Map<String, String> body) {
        return inventarioService.actualizarTenedor(
                CurrentUser.responsableId(), bienId,
                body.get("tenedorNombre"), body.get("tenedorUbicacion"));
    }

    @GetMapping("/responsables/{responsableId}/bienes")
    @Operation(summary = "Lista los bienes actualmente a cargo de un responsable")
    public List<BienDTO> bienesDeResponsable(@PathVariable Long responsableId) {
        return inventarioService.bienesDeResponsable(responsableId);
    }

    @PostMapping("/confirmar-cruce")
    @Operation(summary = "Confirma manualmente un cruce aproximado entre ítems de traslado y bienes del Excel")
    public CargaInventarioResultDTO.TrasladoCompletadoDTO confirmarCruce(
            @Valid @RequestBody ConfirmarCruceRequest request) {
        return inventarioService.confirmarCruce(CurrentUser.responsableId(), request);
    }

    @GetMapping("/bienes/{bienId}/historial")
    @Operation(
            summary = "Historial de custodia de un bien",
            description = "Devuelve la línea de tiempo completa de cambios de responsable "
                    + "del bien: carga inicial, traslados completados y reintegros.")
    public HistorialBienDTO historial(@PathVariable Long bienId) {
        return custodiaService.historial(bienId);
    }

    private void validarArchivo(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new BusinessException("Debe adjuntar un archivo Excel no vacío");
        }
        String nombre = archivo.getOriginalFilename();
        if (nombre == null || !nombre.toLowerCase().endsWith(".xlsx")) {
            throw new BusinessException("El archivo debe tener extensión .xlsx");
        }
    }
}
