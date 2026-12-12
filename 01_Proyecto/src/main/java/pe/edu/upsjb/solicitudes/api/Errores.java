package pe.edu.upsjb.solicitudes.api;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import org.springframework.dao.DataIntegrityViolationException;import java.time.*;import java.util.*;
@RestControllerAdvice public class Errores {
 public record ErrorApi(String codigo,String mensaje,LocalDateTime fecha){}
 @ExceptionHandler(NoSuchElementException.class) public ResponseEntity<ErrorApi> missing(Exception e){return ResponseEntity.status(404).body(new ErrorApi("NO_ENCONTRADO",e.getMessage(),LocalDateTime.now()));}
 @ExceptionHandler({IllegalArgumentException.class,org.springframework.http.converter.HttpMessageNotReadableException.class,org.springframework.web.bind.MethodArgumentNotValidException.class}) public ResponseEntity<ErrorApi> bad(Exception e){return ResponseEntity.badRequest().body(new ErrorApi("DATOS_INVALIDOS",e.getMessage(),LocalDateTime.now()));}
 @ExceptionHandler({IllegalStateException.class,DataIntegrityViolationException.class,org.springframework.orm.ObjectOptimisticLockingFailureException.class}) public ResponseEntity<ErrorApi> conflict(Exception e){return ResponseEntity.status(409).body(new ErrorApi("CONFLICTO",e.getMessage(),LocalDateTime.now()));}
}
