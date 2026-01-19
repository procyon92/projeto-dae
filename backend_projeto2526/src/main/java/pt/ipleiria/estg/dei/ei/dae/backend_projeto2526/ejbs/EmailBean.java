package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless(name = "EmailEJB")
public class EmailBean {

    // Injeção da Sessão de Mail configurada no Wildfly (JNDI)
    // O nome deve coincidir com a configuração no standalone.xml do servidor
    @Resource(name = "java:/jboss/mail/fakeSMTP")
    private Session mailSession;

    private static final Logger logger = Logger.getLogger("EmailBean.logger");

    public void send(String to, String subject, String text) {
        // Criação de uma thread para envio assíncrono
        Thread emailJob = new Thread(() -> {
            Message message = new MimeMessage(mailSession);
            Date timestamp = new Date();
            try {
                // Configuração dos destinatários
                message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(to, false)
                );
                
                // Configuração do assunto e corpo
                message.setSubject(subject);
                message.setText(text);
                message.setSentDate(timestamp);

                // Envio efetivo
                Transport.send(message);
                
                logger.info("Email sent to: " + to);
            } catch (MessagingException e) {
                logger.log(Level.SEVERE, "Error sending email: " + e.getMessage());
            }
        });

        emailJob.start();
    }
}