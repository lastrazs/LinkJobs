package com.linkjobs.service.impl;

import com.linkjobs.entity.Postulacion;
import com.linkjobs.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Value("${app.mail.from:no-reply@linkjobs.com}")
    private String fromAddress;

    @Override
    public void sendPostulacionEstadoCambio(Postulacion postulacion) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");

            Context context = new Context();
            context.setVariable("candidatoNombre", postulacion.getCandidato().getNombre());
            context.setVariable("vacanteTitulo", postulacion.getVacante().getTitulo());
            context.setVariable("estado", postulacion.getEstado().name());
            context.setVariable("empresaNombre", postulacion.getVacante().getEmpresa().getNombre());
            context.setVariable("matchPorcentaje", postulacion.getMatchPorcentaje());

            String html = templateEngine.process("postulacion-status-email", context);

            helper.setTo(postulacion.getCandidato().getUser().getEmail());
            helper.setSubject("Actualizacion de estado de tu postulacion");
            helper.setText(html, true);
            helper.setFrom(fromAddress);

            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new IllegalStateException("No se pudo enviar el correo de estado de postulacion", ex);
        }
    }
}
