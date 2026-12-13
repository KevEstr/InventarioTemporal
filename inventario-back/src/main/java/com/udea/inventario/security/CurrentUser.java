package com.udea.inventario.security;

import com.udea.inventario.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Acceso a la identidad del usuario autenticado en la petición actual.
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static UsuarioPrincipal principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw new BusinessException("No hay un usuario autenticado en la sesión");
        }
        return principal;
    }

    /** Identificador del responsable asociado a la cuenta autenticada. */
    public static Long responsableId() {
        return principal().getResponsableId();
    }
}
