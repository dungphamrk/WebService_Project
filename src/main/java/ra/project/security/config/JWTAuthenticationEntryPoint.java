package ra.project.security.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.ErrorDetail;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;

/**
 * Xử lý các lỗi xác thực JWT (401 Unauthorized)
 * Được gọi khi request không có token hợp lệ hoặc token sai/hết hạn
 */
@Component
public class JWTAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        // Kiểm tra loại lỗi dựa trên attribute set từ JWTFilter
        Exception jwtException = (Exception) request.getAttribute("jwt_exception");

        String message;
        String field = "token";

        if (jwtException instanceof ExpiredJwtException) {
            message = "JWT token has expired";
        } else if (jwtException instanceof SignatureException) {
            message = "Invalid JWT signature";
        } else if (jwtException instanceof MalformedJwtException) {
            message = "Malformed JWT token";
        } else if (jwtException != null) {
            message = jwtException.getMessage();
        } else {
            message = "Unauthorized - Invalid or missing JWT token";
        }

        APIResponse<Object> apiResponse = new APIResponse<>(
                false,
                message,
                null,
                Collections.singletonList(new ErrorDetail(field, message)),
                LocalDateTime.now()
        );

        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        new ObjectMapper().writeValue(response.getOutputStream(), apiResponse);
    }
}
