package pe.edu.upsjb.solicitudes.domain;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.LocalDateTime;
@Entity @Table(name="solicitudes") public class Solicitud {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;@Column(nullable=false,unique=true) public String codigo;
@ManyToOne(optional=false) public Cliente cliente;@ManyToOne public Tecnico tecnico;@Enumerated(EnumType.STRING) public Tipo tipo;public int equipos;@Enumerated(EnumType.STRING) public Prioridad prioridad;@Column(precision=12,scale=2) public BigDecimal costoTotal;@Enumerated(EnumType.STRING) public Estado estado=Estado.REGISTRADA;public LocalDateTime fechaRegistro=LocalDateTime.now();@Version public long version;public String diagnostico;
}
