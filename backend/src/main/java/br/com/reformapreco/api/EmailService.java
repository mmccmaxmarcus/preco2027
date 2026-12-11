package br.com.reformapreco.api;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String host;
    private final String remetente;
    private final String appUrl;
    private final int tokenDias;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.host:}") String host,
                        @Value("${app.mail.from:no-reply@preco2027.com.br}") String remetente,
                        @Value("${app.url:http://localhost:8080}") String appUrl,
                        @Value("${app.relatorio.token-dias:7}") int tokenDias) {
        this.mailSender = mailSender;
        this.host = host;
        this.remetente = remetente;
        this.appUrl = appUrl;
        this.tokenDias = tokenDias;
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
        String valor = "R$ " + pedido.getValor().setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');

        String assunto = "Seu relatório Preço 2027 está pronto — pedido #" + pedido.getId();

        String texto = """
                Preço 2027 — Relatório completo

                O pagamento do pedido #%d foi confirmado.

                Baixe o PDF: %s
                Baixe o CSV:  %s

                O link é pessoal e expira em %d dias.

                As alíquotas de referência são estimativas e mudam por lei. Este relatório
                não substitui a apuração contábil.

                Preço 2027 · preco2027.com.br
                """.formatted(pedido.getId(), linkPdf, linkCsv, tokenDias);

        String html = html(pedido, linkPdf, linkCsv, valor);

        try {
            MimeMessage mensagem = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensagem, true, StandardCharsets.UTF_8.name());
            helper.setFrom(remetente);
            helper.setTo(pedido.getEmail());
            helper.setSubject(assunto);
            helper.setText(texto, html);
            mailSender.send(mensagem);
            log.info("Relatorio do pedido {} enviado para {}", pedido.getId(), pedido.getEmail());
        } catch (Exception e) {
            log.error("Falha ao enviar e-mail do pedido {}: {}", pedido.getId(), e.getMessage());
        }
    }

    private String html(Pedido pedido, String linkPdf, String linkCsv, String valor) {
        return TEMPLATE
                .replace("{{pedido}}", String.valueOf(pedido.getId()))
                .replace("{{valor}}", valor)
                .replace("{{pdf}}", linkPdf)
                .replace("{{csv}}", linkCsv)
                .replace("{{dias}}", String.valueOf(tokenDias));
    }

    private static final String TEMPLATE = """
            <!doctype html>
            <html lang="pt-BR">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>Seu relatório Preço 2027</title>
              <style>
                @media (max-width: 620px) {
                  .container { width: 100% !important; }
                  .px { padding-left: 22px !important; padding-right: 22px !important; }
                  .btn { display: block !important; text-align: center !important; }
                  .col { display: block !important; width: 100% !important; padding-bottom: 10px !important; }
                }
              </style>
            </head>
            <body style="margin:0; padding:0; background-color:#f2f4f7;">
              <div style="display:none; max-height:0; overflow:hidden; opacity:0;">
                Seu relatório completo de precificação está pronto para download.
              </div>

              <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0"
                     style="background-color:#f2f4f7;">
                <tr>
                  <td align="center" style="padding:28px 12px;">

                    <table role="presentation" class="container" width="600" cellpadding="0" cellspacing="0" border="0"
                           style="width:600px; max-width:600px; background-color:#ffffff; border:1px solid #e3e7ec;
                                  border-radius:16px; overflow:hidden;">

                      <tr>
                        <td class="px" style="padding:30px 34px 0 34px;">
                          <span style="font-family:Arial,Helvetica,sans-serif; font-size:18px; font-weight:bold;
                                       color:#0b6b57; letter-spacing:-0.3px;">Preço<span style="color:#12161c;">2027</span></span>
                        </td>
                      </tr>

                      <tr>
                        <td class="px" style="padding:18px 34px 0 34px;">
                          <h1 style="margin:0; font-family:Arial,Helvetica,sans-serif; font-size:25px; line-height:1.25;
                                     color:#12161c; letter-spacing:-0.5px;">Seu relatório está pronto</h1>
                          <p style="margin:12px 0 0 0; font-family:Arial,Helvetica,sans-serif; font-size:15px;
                                    line-height:1.6; color:#5b6572;">
                            Pagamento confirmado. O diagnóstico completo da sua precificação — com o plano de
                            reajuste por produto e os cenários — está disponível abaixo.
                          </p>
                        </td>
                      </tr>

                      <tr>
                        <td class="px" style="padding:22px 34px 0 34px;">
                          <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0"
                                 style="background-color:#f6f7f9; border-radius:12px;">
                            <tr>
                              <td class="col" width="33%" style="padding:14px 16px; font-family:Arial,Helvetica,sans-serif;
                                        font-size:11px; text-transform:uppercase; letter-spacing:0.6px; color:#8a94a1;">
                                Pedido<br>
                                <span style="font-size:15px; font-weight:bold; color:#12161c; text-transform:none;
                                             letter-spacing:0;">#{{pedido}}</span>
                              </td>
                              <td class="col" width="33%" style="padding:14px 16px; font-family:Arial,Helvetica,sans-serif;
                                        font-size:11px; text-transform:uppercase; letter-spacing:0.6px; color:#8a94a1;">
                                Valor<br>
                                <span style="font-size:15px; font-weight:bold; color:#12161c; text-transform:none;
                                             letter-spacing:0;">{{valor}}</span>
                              </td>
                              <td class="col" width="34%" style="padding:14px 16px; font-family:Arial,Helvetica,sans-serif;
                                        font-size:11px; text-transform:uppercase; letter-spacing:0.6px; color:#8a94a1;">
                                Status<br>
                                <span style="font-size:15px; font-weight:bold; color:#0b6b57; text-transform:none;
                                             letter-spacing:0;">Pago</span>
                              </td>
                            </tr>
                          </table>
                        </td>
                      </tr>

                      <tr>
                        <td class="px" style="padding:26px 34px 0 34px;">
                          <table role="presentation" cellpadding="0" cellspacing="0" border="0">
                            <tr>
                              <td style="border-radius:10px; background-color:#0b6b57;">
                                <a class="btn" href="{{pdf}}"
                                   style="display:inline-block; padding:15px 26px; font-family:Arial,Helvetica,sans-serif;
                                          font-size:15px; font-weight:bold; color:#ffffff; text-decoration:none;
                                          border-radius:10px;">Baixar relatório (PDF)</a>
                              </td>
                            </tr>
                          </table>
                          <p style="margin:14px 0 0 0; font-family:Arial,Helvetica,sans-serif; font-size:13px;
                                    line-height:1.5; color:#5b6572;">
                            Precisa da planilha para revisar com seu contador?
                            <a href="{{csv}}" style="color:#0b6b57; font-weight:bold; text-decoration:none;">Baixar CSV</a>
                          </p>
                        </td>
                      </tr>

                      <tr>
                        <td class="px" style="padding:24px 34px 0 34px;">
                          <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0"
                                 style="background-color:#e6f4ef; border-radius:12px;">
                            <tr>
                              <td style="padding:14px 16px; font-family:Arial,Helvetica,sans-serif; font-size:13px;
                                         line-height:1.55; color:#0b5a4a;">
                                Este link é pessoal e expira em <strong>{{dias}} dias</strong>. Guarde o PDF e a
                                planilha no seu computador.
                              </td>
                            </tr>
                          </table>
                        </td>
                      </tr>

                      <tr>
                        <td class="px" style="padding:26px 34px 32px 34px;">
                          <hr style="border:0; border-top:1px solid #e3e7ec; margin:0 0 16px 0;">
                          <p style="margin:0; font-family:Arial,Helvetica,sans-serif; font-size:11px; line-height:1.65;
                                    color:#8a94a1;">
                            Simulação. As alíquotas de referência são estimativas e mudam por lei. O cálculo
                            considera apenas o efeito "por fora" de IBS/CBS; ICMS, ISS e créditos não entram na
                            conta. Este relatório não substitui a apuração contábil.
                          </p>
                          <p style="margin:10px 0 0 0; font-family:Arial,Helvetica,sans-serif; font-size:11px;
                                    color:#8a94a1;">
                            Preço 2027 · preco2027.com.br
                          </p>
                        </td>
                      </tr>

                    </table>

                    <p style="margin:16px 0 0 0; font-family:Arial,Helvetica,sans-serif; font-size:11px;
                              color:#8a94a1; text-align:center;">
                      Você recebeu este e-mail porque comprou o relatório completo no Preço 2027.
                    </p>

                  </td>
                </tr>
              </table>
            </body>
            </html>
            """;
}
