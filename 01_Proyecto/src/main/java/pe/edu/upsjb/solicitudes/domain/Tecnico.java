package pe.edu.upsjb.solicitudes.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "tecnicos")
public class Tecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    public String nombre;

    @NotNull(message = "La especialidad es obligatoria")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public Especialidad especialidad;

    @Column(nullable = false)
    public boolean activo = true;

    public enum Especialidad {
        SOFTWARE,
        HARDWARE,
        AMBAS
    }

    public Tecnico() {
    }

    public boolean compatible(Tipo tipo) {
        return especialidad != null
                && tipo != null
                && (
                    especialidad == Especialidad.AMBAS
                    || especialidad.name().equals(tipo.name())
                );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(Especialidad especialidad) {
        this.especialidad = especialidad;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}