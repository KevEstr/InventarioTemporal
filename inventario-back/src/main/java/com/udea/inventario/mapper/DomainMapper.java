package com.udea.inventario.mapper;

import com.udea.inventario.domain.entity.Bien;
import com.udea.inventario.domain.entity.Reclamacion;
import com.udea.inventario.domain.entity.ReclamacionItem;
import com.udea.inventario.domain.entity.Reintegro;
import com.udea.inventario.domain.entity.ReintegroItem;
import com.udea.inventario.domain.entity.Responsable;
import com.udea.inventario.domain.entity.Traslado;
import com.udea.inventario.domain.entity.TrasladoItem;
import com.udea.inventario.domain.entity.Usuario;
import com.udea.inventario.dto.BienDTO;
import com.udea.inventario.dto.ReclamacionDTO;
import com.udea.inventario.dto.ReintegroDTO;
import com.udea.inventario.dto.ResponsableDTO;
import com.udea.inventario.dto.TrasladoDTO;
import com.udea.inventario.dto.UsuarioDTO;

import java.util.List;

/**
 * Convierte entidades del dominio a sus DTO de transporte. Se mantiene como utilidad
 * estática sin estado para evitar acoplar el dominio a la capa de presentación.
 */
public final class DomainMapper {

    private DomainMapper() {
    }

    public static ResponsableDTO toDto(Responsable r) {
        return new ResponsableDTO(
                r.getId(), r.getCedula(), r.getCodigoEmpleado(), r.getNombre(),
                r.getCorreo(), r.getFacultad(), r.getDepartamento(), r.getDependencia(),
                r.getCentroCosto(), r.getUbicacion());
    }

    public static UsuarioDTO toDto(Usuario u) {
        return new UsuarioDTO(
                u.getId(), u.getCorreo(), u.getNombres(), u.getApellidos(),
                u.getResponsable().getId());
    }

    public static BienDTO toDto(Bien b) {
        Responsable resp = b.getResponsableActual();
        return new BienDTO(
                b.getId(), b.getCodigoActivo(), b.getNumeroInventario(), b.getDescripcion(),
                b.getMarca(), b.getSerial(), b.getUbicacion(), b.getCentroCosto(), b.getEstado(),
                resp == null ? null : resp.getId(),
                resp == null ? null : resp.getNombre(),
                b.getTenedorNombre(), b.getTenedorUbicacion(), false);
    }

    public static BienDTO toDto(Bien b, boolean notificadoPorMi) {
        Responsable resp = b.getResponsableActual();
        return new BienDTO(
                b.getId(), b.getCodigoActivo(), b.getNumeroInventario(), b.getDescripcion(),
                b.getMarca(), b.getSerial(), b.getUbicacion(), b.getCentroCosto(), b.getEstado(),
                resp == null ? null : resp.getId(),
                resp == null ? null : resp.getNombre(),
                b.getTenedorNombre(), b.getTenedorUbicacion(), notificadoPorMi);
    }

    public static TrasladoDTO toDto(Traslado t) {
        return toDto(t, null);
    }

    /**
     * Convierte un traslado a DTO e indica el rol del responsable autenticado
     * ({@code responsableId}) dentro de la solicitud: ORIGEN o DESTINO.
     */
    public static TrasladoDTO toDto(Traslado t, Long responsableId) {
        List<TrasladoDTO.ItemDTO> items = t.getItems().stream()
                .map(DomainMapper::toItemDto)
                .toList();
        String rol = null;
        if (responsableId != null) {
            if (t.getOrigen().getId().equals(responsableId)) {
                rol = "ORIGEN";
            } else if (t.getDestino().getId().equals(responsableId)) {
                rol = "DESTINO";
            }
        }
        return new TrasladoDTO(
                t.getId(), t.getNumero(), t.getFechaSolicitud(), t.getEstado(),
                t.getOrigen().getNombre(), t.getOrigen().getCedula(),
                t.getDestino().getNombre(), t.getDestino().getCedula(),
                t.getEnviadoAt(), t.getCompletadoAt(), rol, items);
    }

    private static TrasladoDTO.ItemDTO toItemDto(TrasladoItem item) {
        return new TrasladoDTO.ItemDTO(
                item.getCodigoActivo(), item.getNumeroInventario(),
                item.getDescripcion(), item.getCantidad());
    }

    public static ReclamacionDTO toDto(Reclamacion r) {
        List<ReclamacionDTO.ItemDTO> items = r.getItems().stream()
                .map(DomainMapper::toReclamacionItemDto)
                .toList();
        return new ReclamacionDTO(
                r.getId(),
                r.getResponsableOrigen().getNombre(),
                r.getResponsableOrigen().getCedula(),
                r.getReclamanteNombre(),
                r.getReclamanteCedula(),
                r.getReclamanteCorreo(),
                r.getReclamanteUbicacion(),
                r.getObservaciones(),
                r.getEstado(),
                r.getTraslado() == null ? null : r.getTraslado().getId(),
                r.getCreatedAt(),
                r.getAtendidaAt(),
                items);
    }

    private static ReclamacionDTO.ItemDTO toReclamacionItemDto(ReclamacionItem item) {
        return new ReclamacionDTO.ItemDTO(
                item.getCodigoActivo(), item.getNumeroInventario(), item.getDescripcion());
    }

    public static ReintegroDTO toDto(Reintegro r) {
        List<ReintegroDTO.ItemDTO> items = r.getItems().stream()
                .map(DomainMapper::toReintegroItemDto)
                .toList();
        return new ReintegroDTO(
                r.getId(), r.getFechaSolicitud(), r.getEstado(), r.getNumeroTicket(),
                r.getTelefono(), r.getUbicacionFisica(), r.getFormalizadoAt(),
                r.getCreatedAt(), items);
    }

    private static ReintegroDTO.ItemDTO toReintegroItemDto(ReintegroItem item) {
        return new ReintegroDTO.ItemDTO(
                item.getCodigoActivo(), item.getNumeroInventario(), item.getDescripcion(),
                item.getMarca(), item.getSerial(), item.getUbicacion());
    }
}
