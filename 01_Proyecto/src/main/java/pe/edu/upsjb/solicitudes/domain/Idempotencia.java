package pe.edu.upsjb.solicitudes.domain;
import jakarta.persistence.*;
@Entity public class Idempotencia { @Id @Column(name="clave",length=150) public String clave;@Column(nullable=false,length=64) public String hash;@OneToOne public Solicitud solicitud;public Idempotencia(){}public Idempotencia(String c,String h,Solicitud s){clave=c;hash=h;solicitud=s;} }
