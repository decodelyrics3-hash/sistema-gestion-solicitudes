package pe.edu.upsjb.solicitudes.api;
import pe.edu.upsjb.solicitudes.domain.*;import pe.edu.upsjb.solicitudes.repo.*;import pe.edu.upsjb.solicitudes.service.*;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import org.springframework.data.domain.*;import jakarta.validation.Valid;import java.time.*;import java.util.*;import java.security.*;import java.nio.charset.StandardCharsets;
@RestController @RequestMapping("/api") public class ApiController {
 private final SolicitudService ss;private final ClienteService cs;private final TecnicoService ts;private final IdempotenciaRepository ir;
 public ApiController(SolicitudService s,ClienteService c,TecnicoService t,IdempotenciaRepository i){ss=s;cs=c;ts=t;ir=i;}
 public record CrearSolicitud(Long clienteId,Tipo tipo,int equipos,Prioridad prioridad){}public record CambiarEstado(Estado destino,long version,Long tecnicoId,String detalle){}
 @GetMapping("/clientes") public List<Cliente> clientes(){return cs.listar();}
 @PostMapping("/clientes") public ResponseEntity<Cliente> cliente(@Valid @RequestBody Cliente c){return ResponseEntity.status(201).body(cs.crear(c));}
 @GetMapping("/tecnicos") public List<Tecnico> tecnicos(){return ts.listar();}
 @GetMapping("/solicitudes") public Page<Solicitud> listar(@RequestParam(required=false) Estado estado,@RequestParam(required=false) Prioridad prioridad,@RequestParam(required=false) Long tecnico,@RequestParam(required=false) Long cliente,@RequestParam(required=false) LocalDate desde,@RequestParam(required=false) LocalDate hasta,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return ss.listar(estado,prioridad,tecnico,cliente,desde,hasta,Math.max(0,page),Math.min(100,Math.max(1,size)));}
 @GetMapping("/solicitudes/{id}") public Solicitud detalle(@PathVariable Long id){return ss.obtener(id);}
 private String digest(CrearSolicitud r){try{byte[] bytes=MessageDigest.getInstance("SHA-256").digest((r.clienteId()+"|"+r.tipo()+"|"+r.equipos()+"|"+r.prioridad()).getBytes(StandardCharsets.UTF_8));return HexFormat.of().formatHex(bytes);}catch(Exception e){throw new IllegalStateException(e);}}
 @PostMapping("/solicitudes") public synchronized ResponseEntity<Solicitud> crear(@RequestHeader("Idempotency-Key") String key,@RequestBody CrearSolicitud r){if(key.isBlank())throw new IllegalArgumentException("Idempotency-Key obligatorio");String hash=digest(r);Optional<Idempotencia> old=ir.findById(key);if(old.isPresent()){if(!old.get().hash.equals(hash))throw new IllegalStateException("Clave reutilizada con contenido diferente");return ResponseEntity.ok(old.get().solicitud);}Solicitud s=ss.crear(r.clienteId(),r.tipo(),r.equipos(),r.prioridad());ir.save(new Idempotencia(key,hash,s));return ResponseEntity.status(201).body(s);}
 @PatchMapping("/solicitudes/{id}/estado") public Solicitud cambiar(@PathVariable Long id,@RequestBody CambiarEstado r){return ss.cambiar(id,r.version(),r.destino(),r.tecnicoId(),r.detalle());}
 @GetMapping("/solicitudes/{id}/historial") public List<HistorialEstado> historial(@PathVariable Long id){return ss.historial(id);}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){return ss.dashboard();}
}
