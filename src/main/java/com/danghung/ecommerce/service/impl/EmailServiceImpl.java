package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.service.itf.EmailService;

import lombok.RequiredArgsConstructor;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "EMAIL-SERVICE")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailServiceImpl implements EmailService {

    RestClient brevoRestClient;

    @Value("${spring.brevo.api-key}")
    @NonFinal String apiKey;

    @Value("${spring.brevo.from-email}")
    @NonFinal String fromEmail;

    @Value("${spring.brevo.from-name}")
    @NonFinal String fromName;

    @Override
    @Async("emailTaskExecutor")
    public CompletableFuture<Boolean> sendOrderStatusEmail(String to, String name, String message) {
        boolean success = send(to, "Cập nhật đơn hàng - TechStore", buildOrderStatusHtml(name, message), "Trạng thái đơn hàng");
        return CompletableFuture.completedFuture(success);
    }

    private boolean send(String to, String subject, String htmlContent, String type) {
        Map<String, Object> body = Map.of(
                "sender", Map.of("email", fromEmail, "name", fromName),
                "to", List.of(Map.of("email", to)),
                "subject", subject,
                "htmlContent", htmlContent
        );
        try {
            brevoRestClient.post()
                           .uri("/smtp/email")
                           .header("api-key", apiKey)
                           .body(body)
                           .retrieve()
                           .toBodilessEntity();
            log.info("[{}] Gửi email thành công", type);
            return true;
        } catch (RestClientException ex) {
            log.error("[{}] Gửi email thất bại: {}", type, ex.getMessage());
            return false;
        }
    }




    @Override
    @Async("emailTaskExecutor")
    public void sendVerificationEmail(String to, String name, String otp) {
        send(to, "Xác thực tài khoản - TechStore", buildOtpHtml(name, otp), "Xác thực tài khoản");
    }

    @Override
    @Async("emailTaskExecutor")
    public void sendResetPasswordEmail(String to, String name, String resetCode) {
        send(to, "Đặt lại mật khẩu - TechStore", buildResetPasswordHtml(name, resetCode), "Đặt lại mật khẩu");
    }

    private String buildOtpHtml(String name, String otp) {
        return """
            <!DOCTYPE html>
            <html lang="vi">
            <head><meta charset="UTF-8"/></head>
            <body style="margin:0;padding:0;background:#f0f4f8;font-family:'Segoe UI',Arial,sans-serif;">
              <table width="100%" cellpadding="0" cellspacing="0" style="padding:40px 0;">
                <tr><td align="center">
                  <table width="560" cellpadding="0" cellspacing="0"
                    style="background:#fff;border-radius:16px;overflow:hidden;box-shadow:0 4px 24px rgba(0,0,0,0.08);">
                    <tr>
                      <td style="background:linear-gradient(135deg,#667eea,#764ba2);padding:40px;text-align:center;">
                        <div style="font-size:36px;">🛍️</div>
                        <h1 style="color:#fff;margin:8px 0 0;font-size:24px;">TechStore</h1>
                      </td>
                    </tr>
                    <tr>
                      <td style="padding:40px;">
                        <h2 style="color:#1a202c;margin:0 0 8px;">Xin chào, {{name}}! 👋</h2>
                        <p style="color:#718096;font-size:15px;line-height:1.6;margin:0 0 28px;">
                          Vui lòng nhập mã bên dưới để xác thực tài khoản TechStore của bạn.
                        </p>
                        <div style="background:#f7f5ff;border:2px dashed #764ba2;border-radius:12px;
                                    padding:28px;text-align:center;margin-bottom:24px;">
                          <p style="margin:0 0 8px;color:#9a8abf;font-size:12px;
                                    text-transform:uppercase;letter-spacing:2px;">Mã xác thực</p>
                          <div style="font-size:42px;font-weight:800;letter-spacing:12px;
                                      color:#667eea;font-family:'Courier New',monospace;">{{otp}}</div>
                        </div>
                        <div style="background:#fff8e1;border-left:4px solid #f6ad55;
                                    border-radius:6px;padding:14px 18px;">
                          <p style="margin:0;color:#92400e;font-size:14px;">
                            ⏱ Mã có hiệu lực trong <strong>30 phút</strong>.
                            Không chia sẻ mã này với bất kỳ ai.
                          </p>
                        </div>
                      </td>
                    </tr>
                    <tr>
                      <td style="background:#f7fafc;padding:20px 40px;border-top:1px solid #e2e8f0;text-align:center;">
                        <p style="margin:0;color:#cbd5e0;font-size:12px;">© 2026 TechStore</p>
                      </td>
                    </tr>
                  </table>
                </td></tr>
              </table>
            </body>
            </html>
            """
                .replace("{{name}}", safe(name))
                .replace("{{otp}}", safe(otp));
    }

    private String buildResetPasswordHtml(String name, String resetCode) {
        return """
            <!DOCTYPE html>
            <html lang="vi">
            <head><meta charset="UTF-8"/></head>
            <body style="margin:0;padding:0;background:#f0f4f8;font-family:'Segoe UI',Arial,sans-serif;">
              <table width="100%" cellpadding="0" cellspacing="0" style="padding:40px 0;">
                <tr><td align="center">
                  <table width="560" cellpadding="0" cellspacing="0"
                    style="background:#fff;border-radius:16px;overflow:hidden;box-shadow:0 4px 24px rgba(0,0,0,0.08);">
                    <tr>
                      <td style="background:linear-gradient(135deg,#f093fb,#f5576c);padding:40px;text-align:center;">
                        <div style="font-size:36px;">🔐</div>
                        <h1 style="color:#fff;margin:8px 0 0;font-size:24px;">TechStore</h1>
                      </td>
                    </tr>
                    <tr>
                      <td style="padding:40px;">
                        <h2 style="color:#1a202c;margin:0 0 8px;">Đặt lại mật khẩu</h2>
                        <p style="color:#718096;font-size:15px;line-height:1.6;margin:0 0 28px;">
                          Xin chào <strong>{{name}}</strong>, hãy sử dụng mã bên dưới để đặt lại mật khẩu của bạn.
                        </p>
                        <div style="background:#fff5f5;border:2px dashed #f5576c;border-radius:12px;
                                    padding:28px;text-align:center;margin-bottom:24px;">
                          <p style="margin:0 0 8px;color:#c53030;font-size:12px;
                                    text-transform:uppercase;letter-spacing:2px;">Mã đặt lại mật khẩu</p>
                          <div style="font-size:42px;font-weight:800;letter-spacing:12px;
                                      color:#f5576c;font-family:'Courier New',monospace;">{{resetCode}}</div>
                        </div>
                        <div style="background:#fff8e1;border-left:4px solid #f6ad55;
                                    border-radius:6px;padding:14px 18px;margin-bottom:12px;">
                          <p style="margin:0;color:#92400e;font-size:14px;">
                            ⏱ Mã có hiệu lực trong <strong>30 phút</strong>.
                          </p>
                        </div>
                        <div style="background:#ebf8ff;border-left:4px solid #63b3ed;
                                    border-radius:6px;padding:14px 18px;">
                          <p style="margin:0;color:#2c5282;font-size:14px;">
                            🛡 Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này.
                          </p>
                        </div>
                      </td>
                    </tr>
                    <tr>
                      <td style="background:#f7fafc;padding:20px 40px;border-top:1px solid #e2e8f0;text-align:center;">
                        <p style="margin:0;color:#cbd5e0;font-size:12px;">© 2026 TechStore</p>
                      </td>
                    </tr>
                  </table>
                </td></tr>
              </table>
            </body>
            </html>
            """
                .replace("{{name}}", safe(name))
                .replace("{{resetCode}}", safe(resetCode));
    }

    private String buildOrderStatusHtml(String name, String message) {
        return """
            <!DOCTYPE html>
            <html lang="vi">
            <head><meta charset="UTF-8"/></head>
            <body style="margin:0;padding:0;background:#f0f4f8;font-family:'Segoe UI',Arial,sans-serif;">
              <table width="100%" cellpadding="0" cellspacing="0" style="padding:40px 0;">
                <tr><td align="center">
                  <table width="560" cellpadding="0" cellspacing="0"
                    style="width:100%;max-width:560px;background:#fff;border-radius:16px;overflow:hidden;box-shadow:0 4px 24px rgba(0,0,0,0.08);">
                    <tr>
                      <td style="background:linear-gradient(135deg,#667eea,#764ba2);padding:40px;text-align:center;">
                        <h1 style="color:#fff;margin:0;font-size:24px;">TechStore</h1>
                      </td>
                    </tr>
                    <tr>
                      <td style="padding:40px;">
                        <h2 style="color:#1a202c;margin:0 0 8px;">Cập nhật đơn hàng</h2>
                        <p style="color:#475569;font-size:15px;line-height:1.6;margin:0 0 24px;">
                          Xin chào <strong>{{name}}</strong>, TechStore gửi bạn thông tin mới về đơn hàng.
                        </p>
                        <div style="background:#f7f5ff;border:1px solid #e5def5;border-radius:12px;padding:24px;">
                          <p style="color:#49366d;font-size:16px;line-height:1.7;margin:0;white-space:pre-wrap;overflow-wrap:anywhere;">{{message}}</p>
                        </div>
                        <p style="color:#475569;font-size:14px;line-height:1.6;margin:24px 0 0;">
                          Bạn có thể xem hành trình đơn hàng trong tài khoản TechStore của mình.
                        </p>
                      </td>
                    </tr>
                    <tr>
                      <td style="background:#f7fafc;padding:20px 40px;border-top:1px solid #e2e8f0;text-align:center;">
                        <p style="margin:0;color:#64748b;font-size:12px;">© 2026 TechStore</p>
                      </td>
                    </tr>
                  </table>
                </td></tr>
              </table>
            </body>
            </html>
            """
                .replace("{{name}}", safe(name))
                .replace("{{message}}", safe(message));
    }

    private String safe(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;");
    }
}
