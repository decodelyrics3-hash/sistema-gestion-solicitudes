package pe.edu.upsjb.solicitudes.domain;
import jakarta.persistence.*;import java.time.LocalDateTime;
@Entity public class HistorialEstado { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;@ManyToOne(optional=false) public Solicitud solicitud;@Enumerated(EnumType.STRING) public Estado anterior;@Enumerated(EnumType.STRING) public Estado nuevo;@Column(length=1000) public String detalle;public LocalDateTime fechaCambio=LocalDateTime.now(); }
