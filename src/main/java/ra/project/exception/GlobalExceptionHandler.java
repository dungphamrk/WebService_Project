package ra.project.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.apache.coyote.BadRequestException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.ErrorDetail;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Hàm tạo response lỗi chuẩn APIResponse
     */
    private ResponseEntity<APIResponse<Object>> buildErrorResponse(
            HttpStatus status,
            String message,
            List<ErrorDetail> errors
    ) {
        APIResponse<Object> response = new APIResponse<>(
                false,
                message,
                null, // data null khi lỗi
                errors,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(response, status);
    }

    /** 1. Lỗi validation @Valid trong body */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<APIResponse<Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        List<ErrorDetail> errorDetails = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorDetail(error.getField(), error.getDefaultMessage()))
                .collect(Collectors.toList());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid input", errorDetails);
    }

    /** 2. Lỗi validation @Validated (param/path variable) */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<APIResponse<Object>> handleConstraintViolationException(ConstraintViolationException ex) {
        List<ErrorDetail> errorDetails = ex.getConstraintViolations().stream()
                .map(cv -> new ErrorDetail(cv.getPropertyPath().toString(), cv.getMessage()))
                .collect(Collectors.toList());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Constraint violation", errorDetails);
    }

    /** 3. Không tìm thấy phần tử */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<APIResponse<Object>> handleNoSuchElementException(NoSuchElementException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Resource not found",
                Collections.singletonList(new ErrorDetail("id", ex.getMessage())));
    }

    /** 4. Lỗi parse ngày giờ */
    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<APIResponse<Object>> handleDateTimeParseException(DateTimeParseException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid date format",
                Collections.singletonList(new ErrorDetail("date", ex.getParsedString())));
    }

    /** 5. Không tìm thấy tài nguyên */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<APIResponse<Object>> handleNoResourceFoundException(NoResourceFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Resource not found",
                Collections.singletonList(new ErrorDetail("path", ex.getMessage())));
    }

    /** 6. Bad request chung */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<APIResponse<Object>> handleBadRequestException(BadRequestException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad request",
                Collections.singletonList(new ErrorDetail("request", ex.getMessage())));
    }

    /** 7. Sai phương thức HTTP */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<APIResponse<Object>> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return buildErrorResponse(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed",
                Collections.singletonList(new ErrorDetail("method", ex.getMessage())));
    }

    /** 8. Content-Type không hỗ trợ */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<APIResponse<Object>> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        return buildErrorResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type",
                Collections.singletonList(new ErrorDetail("content-type", ex.getMessage())));
    }

    /** 9. Accept header không phù hợp */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<APIResponse<Object>> handleHttpMediaTypeNotAcceptable(HttpMediaTypeNotAcceptableException ex) {
        return buildErrorResponse(HttpStatus.NOT_ACCEPTABLE, "Media type not acceptable",
                Collections.singletonList(new ErrorDetail("accept", ex.getMessage())));
    }

    /** 10. Thiếu query parameter */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<APIResponse<Object>> handleMissingServletRequestParameter(MissingServletRequestParameterException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Missing request parameter",
                Collections.singletonList(new ErrorDetail(ex.getParameterName(), "Parameter is required")));
    }

    /** 11. Thiếu path variable */
    @ExceptionHandler(MissingPathVariableException.class)
    public ResponseEntity<APIResponse<Object>> handleMissingPathVariable(MissingPathVariableException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Missing path variable",
                Collections.singletonList(new ErrorDetail(ex.getVariableName(), "Path variable is required")));
    }

    /** 12. Lỗi JSON body không đọc được */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<APIResponse<Object>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Malformed JSON request",
                Collections.singletonList(new ErrorDetail("body", ex.getMessage())));
    }

    /** 13. Lỗi ghi dữ liệu ra response */
    @ExceptionHandler(HttpMessageNotWritableException.class)
    public ResponseEntity<APIResponse<Object>> handleHttpMessageNotWritable(HttpMessageNotWritableException ex) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Error writing response",
                Collections.singletonList(new ErrorDetail("response", ex.getMessage())));
    }

    /** 14. Kiểu dữ liệu không khớp */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<APIResponse<Object>> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Type mismatch",
                Collections.singletonList(new ErrorDetail(ex.getName(), "Expected type: " + ex.getRequiredType().getSimpleName())));
    }

    /** 15. Không đủ quyền truy cập */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<APIResponse<Object>> handleAccessDenied(AccessDeniedException ex) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, "Access denied",
                Collections.singletonList(new ErrorDetail("authorization", ex.getMessage())));
    }

    /** 16. Lỗi vi phạm ràng buộc DB */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<APIResponse<Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        return buildErrorResponse(HttpStatus.CONFLICT, "Data integrity violation",
                Collections.singletonList(new ErrorDetail("database", ex.getMessage())));
    }

    /** 17. Entity không tồn tại */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<APIResponse<Object>> handleEntityNotFound(EntityNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Entity not found",
                Collections.singletonList(new ErrorDetail("entity", ex.getMessage())));
    }

    /** 18. Fallback cho tất cả lỗi khác */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<APIResponse<Object>> handleGenericException(Exception ex) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error",
                Collections.singletonList(new ErrorDetail("error", ex.getMessage())));
    }
}
