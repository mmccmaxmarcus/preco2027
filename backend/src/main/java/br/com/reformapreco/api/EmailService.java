package br.com.reformapreco.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String host;
    private final String remetente;
    private final String appUrl;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.host:}") String host,
                        @Value("${app.mail.from:no-reply@preco2027.com.br}") String remetente,
                        @Value("${app.url:http://localhost:8080}") String appUrl) {
        this.mailSender = mailSender;
        this.host = host;
        this.remetente = remetente;
        this.appUrl = appUrl;
    }

    public boolean configurado() {
        return host != null && !host.isBlank();
    }

    /** Envia o link assinado do relatorio para o e-mail do pedido. */
    public void enviarRelatorio(Pedido pedido, String token) {
        if (!configurado()) {
            log.warn("SMTP nao configurado; e-mail do pedido {} nao enviado.", pedido.getId());
            return;
        }
        if (token == null || token.isBlank()) {
            log.warn("Pedido {} pago sem token de download; e-mail nao enviado.", pedido.getId());
            return;
        }

        String linkPdf = appUrl + "/api/relatorios/" + token;
        String linkCsv = linkPdf + "/csv";

        String texto = """
                Ola!

                O pagamento do seu pedido #%d foi confirmado.

                Seu relatorio completo de precificacao esta pronto:
                %s

                A planilha (CSV), para abrir no Excel e revisar com seu contador:
                %s

                O link fica valido por alguns dias. Se precisar de uma nova copia,
                responda este e-mail.

                Observacao: as aliquotas de referencia sao estimativas e mudam por lei.
                O relatorio nao substitui a apuracao contabil.

                Preco 2027
                """.formatted(pedido.getId(), linkPdf, linkCsv);

        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setFrom(remetente);
        mensagem.setTo(pedido.getEmail());
        mensagem.setSubject("Seu relatorio Preco 2027 - pedido #" + pedido.getId());
        mensagem.setText(texto);

        try {
            mailSender.send(mensagem);
            log.info("Relatorio do pedido {} enviado para {}", pedido.getId(), pedido.getEmail());
        } catch (RuntimeException e) {
            log.error("Falha ao enviar e-mail do pedido {}: {}", pedido.getId(), e.getMessage());
        }
    }
}
