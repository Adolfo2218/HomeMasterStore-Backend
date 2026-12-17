package cl.duoc.homemaster.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    public record ErrorResponse(Instant timestamp, int status, String error, String message, Map<String,String> fields) {}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validacion(MethodArgumentNotValidException ex) {
        Map<String,String> campos=new LinkedHashMap<>();
        for(FieldError e:ex.getBindingResult().getFieldErrors()) campos.putIfAbsent(e.getField(),e.getDefaultMessage());
        String mensaje=campos.entrySet().stream().map(e->e.getKey()+": "+e.getValue()).reduce((a,b)->a+"; "+b).orElse("Datos inválidos");
        return ResponseEntity.badRequest().body(new ErrorResponse(Instant.now(),400,"Bad Request",mensaje,campos));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> jsonInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(Instant.now(),400,"Bad Request","El cuerpo JSON no tiene el formato esperado",Map.of()));
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> estado(ResponseStatusException ex) {
        HttpStatus status=HttpStatus.valueOf(ex.getStatusCode().value());
        return ResponseEntity.status(status).body(new ErrorResponse(Instant.now(),status.value(),status.getReasonPhrase(),ex.getReason(),Map.of()));
    }
}
