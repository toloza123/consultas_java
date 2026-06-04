package modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "lecturas_biometricas")
public class LecturaBiometrica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El tipo es obligatorio")
    @Column(name = "tipo", nullable = false, length = 80)
    private String tipo;

    @NotBlank(message = "El valor es obligatorio")
    @Column(name = "valor", nullable = false, length = 50)
    private String valor;

    @Column(name = "notas", length = 500)
    private String notas;

    /** Descripción/comentario específico para este campo (ej: observación sobre la glucosa) */
    @Column(name = "notas_campo", length = 500)
    private String notasCampo;

    /** ID de sesión: todas las lecturas de la misma consulta comparten este valor */
    @Column(name = "id_sesion", nullable = false)
    private Long idSesion;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_medico")
    private Medico medico;

    public LecturaBiometrica() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public String getNotasCampo() { return notasCampo; }
    public void setNotasCampo(String notasCampo) { this.notasCampo = notasCampo; }
    public Long getIdSesion() { return idSesion; }
    public void setIdSesion(Long idSesion) { this.idSesion = idSesion; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Medico getMedico() { return medico; }
    public void setMedico(Medico medico) { this.medico = medico; }
}
