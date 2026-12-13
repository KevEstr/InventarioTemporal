package com.udea.inventario.service;

import com.udea.inventario.exception.BusinessException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Implementación de {@link NotificacionService} basada en SMTP (JavaMail).
 *
 * <p>Si el envío de correo está deshabilitado por configuración
 * ({@code inventario.email.enabled=false}) se registra la intención en el log y no se
 * realiza el envío, lo que facilita el desarrollo y las pruebas sin un servidor SMTP.</p>
 */
@Service
public class EmailNotificacionService implements NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificacionService.class);

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;

    public EmailNotificacionService(JavaMailSender mailSender,
                                    @Value("${inventario.email.enabled:false}") boolean enabled,
                                    @Value("${inventario.email.from:no-reply@udea.edu.co}") String from) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
    }

    @Override
    public void enviarDocumento(String destinatario, String asunto, String cuerpo,
                                String nombreArchivo, byte[] adjunto) {
        if (!StringUtils.hasText(destinatario)) {
            throw new BusinessException("El destinatario del correo no puede estar vacío");
        }
        if (!enabled) {
            log.info("[EMAIL DESHABILITADO] Se omitió envío a '{}' con asunto '{}' (adjunto: {})",
                    destinatario, asunto, adjunto == null ? "ninguno" : adjunto.length + " bytes");
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            boolean conAdjunto = adjunto != null && adjunto.length > 0;
            MimeMessageHelper helper = new MimeMessageHelper(message, conAdjunto, "UTF-8");
            helper.setFrom(from);
            helper.setTo(destinatario);
            helper.setSubject(asunto);
            helper.setText(cuerpo, false);
            if (conAdjunto) {
                helper.addAttachment(nombreArchivo, new ByteArrayResource(adjunto));
            }
            mailSender.send(message);
            log.info("Mensaje '{}' enviado a '{}'", asunto, destinatario);
        } catch (Exception ex) {
            throw new BusinessException("No se pudo enviar el correo a " + destinatario, ex);
        }
    }
}
