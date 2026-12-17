package cl.duoc.homemaster.orden;

import cl.duoc.homemaster.usuario.Usuario;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="ordenes")
public class Orden {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.EAGER, optional=false) @JoinColumn(name="usuario_id", nullable=false) private Usuario cliente;
    @Column(nullable=false, length=300) private String direccionEntrega;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal total;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private EstadoOrden estado=EstadoOrden.RECIBIDA;
    @Column(nullable=false) private Instant creadaEn=Instant.now();
    @OneToMany(mappedBy="orden", cascade=CascadeType.ALL, orphanRemoval=true, fetch=FetchType.EAGER) private List<DetalleOrden> detalles=new ArrayList<>();
    public Long getId(){return id;} public Usuario getCliente(){return cliente;} public void setCliente(Usuario v){cliente=v;}
    public String getDireccionEntrega(){return direccionEntrega;} public void setDireccionEntrega(String v){direccionEntrega=v;}
    public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal v){total=v;}
    public EstadoOrden getEstado(){return estado;} public void setEstado(EstadoOrden v){estado=v;}
    public Instant getCreadaEn(){return creadaEn;} public void setCreadaEn(Instant v){creadaEn=v;}
    public List<DetalleOrden> getDetalles(){return detalles;}
    public void agregarDetalle(DetalleOrden d){detalles.add(d);d.setOrden(this);}
}
