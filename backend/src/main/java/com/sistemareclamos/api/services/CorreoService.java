package com.sistemareclamos.api.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CorreoService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    @Async
    public void enviarCorreo(String destinatario, String asunto, String cuerpo) {
        if (destinatario == null || destinatario.isBlank()) {
            return;
        }
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(remitente);
            mensaje.setTo(destinatario);
            mensaje.setSubject(asunto);
            mensaje.setText(cuerpo);

            mailSender.send(mensaje);
            log.info("Correo enviado correctamente a {}", destinatario);
        } catch (Exception e) {
            // Se registra el error sin detener la transacción del reclamo
            log.error("No se pudo enviar el correo a {}: {}", destinatario, e.getMessage());
        }
    }

    public void notificarReclamoRegistrado(String correoCiudadano, String nombreCiudadano, Long codigoReclamo, String asuntoReclamo) {
        String asunto = "Reclamo registrado #" + codigoReclamo;
        String cuerpo = String.format(
                "Hola %s,\n\n" +
                        "Tu reclamo ha sido registrado correctamente en el sistema.\n" +
                        "Código de reclamo: #%d\n" +
                        "Asunto: %s\n\n" +
                        "Te notificaremos cuando sea asignado a un funcionario para su atención.\n\n" +
                        "Saludos cordiales,\nSistema de Reclamos",
                nombreCiudadano != null && !nombreCiudadano.isBlank() ? nombreCiudadano : "Ciudadano",
                codigoReclamo,
                asuntoReclamo
        );
        enviarCorreo(correoCiudadano, asunto, cuerpo);
    }

    public void notificarReclamoAsignado(String correoFuncionario, String nombreFuncionario, Long codigoReclamo, String asuntoReclamo) {
        String asunto = "Nuevo reclamo asignado #" + codigoReclamo;
        String cuerpo = String.format(
                "Hola %s,\n\n" +
                        "Se te ha asignado un nuevo reclamo para su revisión y atención.\n" +
                        "Código de reclamo: #%d\n" +
                        "Asunto: %s\n\n" +
                        "Ingresa al sistema para gestionar el caso.\n\n" +
                        "Saludos cordiales,\nSistema de Reclamos",
                nombreFuncionario != null && !nombreFuncionario.isBlank() ? nombreFuncionario : "Funcionario",
                codigoReclamo,
                asuntoReclamo
        );
        enviarCorreo(correoFuncionario, asunto, cuerpo);
    }
}