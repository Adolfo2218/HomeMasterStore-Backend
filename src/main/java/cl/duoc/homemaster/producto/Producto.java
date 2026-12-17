package cl.duoc.homemaster.producto;

import cl.duoc.homemaster.categoria.Categoria;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(max = 120) @Column(nullable = false, length = 120)
    private String nombre;

    @Size(max = 500) @Column(length = 500)
    private String descripcion;

    @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @NotBlank @Column(nullable = false)
    private String imagen;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    // Conserva la columna de texto de la versión H2 anterior durante la migración gradual.
    @Column(name = "categoria", nullable = false, length = 80)
    private String categoriaTexto;

    @NotNull @Min(0) @Column(nullable = true)
    private Integer stock = 0;

    @Size(max = 40)
    private String etiqueta;

    public Producto() {}
    public Producto(String nombre, BigDecimal precio, String imagen, Categoria categoria, String etiqueta, Integer stock) {
        this.nombre = nombre; this.precio = precio; this.imagen = imagen;
        setCategoria(categoria); this.etiqueta = etiqueta; this.stock = stock;
    }
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; this.categoriaTexto = categoria == null ? null : categoria.getNombre(); }
    public String getCategoriaTexto() { return categoriaTexto; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getEtiqueta() { return etiqueta; }
    public void setEtiqueta(String etiqueta) { this.etiqueta = etiqueta; }
}
