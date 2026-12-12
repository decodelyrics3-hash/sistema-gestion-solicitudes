package pe.edu.upsjb.solicitudes.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(
    name = "clientes",
    uniqueConstraints = @UniqueConstraint(
        columnNames = "documento"
    )
)
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    public String nombre;

    @NotBlank(message = "El documento es obligatorio")
    @Column(nullable = false, unique = true)
    public String documento;

    @Email(message = "Ingrese un correo válido")
    @NotBlank(message = "El correo es obligatorio")
    @Column(nullable = false)
    public String correo;

    public boolean corporativo = false;

    public Cliente() {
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

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public boolean isCorporativo() {
        return corporativo;
    }

    public void setCorporativo(boolean corporativo) {
        this.corporativo = corporativo;
    }
}