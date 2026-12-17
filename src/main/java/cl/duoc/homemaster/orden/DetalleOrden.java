package cl.duoc.homemaster.orden;

import cl.duoc.homemaster.producto.Producto;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="detalle_ordenes")
public class DetalleOrden {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.EAGER, optional=false) @JoinColumn(name="orden_id", nullable=false) private Orden orden;
    @ManyToOne(fetch=FetchType.EAGER, optional=false) @JoinColumn(name="producto_id", nullable=false) private Producto producto;
    @Column(nullable=false, length=120) private String nombreProducto;
    @Column(nullable=false) private Integer cantidad;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal precioUnitario;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal subtotal;
    public Long getId(){return id;} public Orden getOrden(){return orden;} public void setOrden(Orden v){orden=v;}
    public Producto getProducto(){return producto;} public void setProducto(Producto v){producto=v;}
    public String getNombreProducto(){return nombreProducto;} public void setNombreProducto(String v){nombreProducto=v;}
    public Integer getCantidad(){return cantidad;} public void setCantidad(Integer v){cantidad=v;}
    public BigDecimal getPrecioUnitario(){return precioUnitario;} public void setPrecioUnitario(BigDecimal v){precioUnitario=v;}
    public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal v){subtotal=v;}
}
