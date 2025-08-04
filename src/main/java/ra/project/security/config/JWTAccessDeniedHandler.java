package ra.project.security.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.ErrorDetail;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;

/**
 * Xử lý các lỗi phân quyền (403 Forbidden)
 * Được gọi khi user đã xác thực nhưng không đủ quyền truy cập
 */
@Component
public class JWTAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        APIResponse<Object> apiResponse = new APIResponse<>(
                false,
                "Access denied - insufficient permissions",
                null,
                Collections.singletonList(new ErrorDetail("authorization", accessDeniedException.getMessage())),
                LocalDateTime.now()
        );

        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        new ObjectMapper().writeValue(response.getOutputStream(), apiResponse);
    }
}
