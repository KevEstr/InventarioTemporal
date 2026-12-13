package com.udea.inventario.security;

import com.udea.inventario.domain.entity.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Adapta una entidad {@link Usuario} al contrato {@link UserDetails} de Spring Security.
 * Expone el id del usuario y de su responsable para usarlos en la capa de servicio.
 */
public class UsuarioPrincipal implements UserDetails {

    private final Long usuarioId;
    private final Long responsableId;
    private final String correo;
    private final String passwordHash;
    private final boolean activo;

    public UsuarioPrincipal(Usuario usuario) {
        this.usuarioId = usuario.getId();
        this.responsableId = usuario.getResponsable().getId();
        this.correo = usuario.getCorreo();
        this.passwordHash = usuario.getPasswordHash();
        this.activo = usuario.isActivo();
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Long getResponsableId() {
        return responsableId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Sin roles por ahora: todos los usuarios autenticados tienen el mismo acceso.
        return List.of();
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
