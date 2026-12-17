package cl.duoc.homemaster.config;

import cl.duoc.homemaster.categoria.Categoria;
import cl.duoc.homemaster.categoria.CategoriaRepository;
import cl.duoc.homemaster.producto.Producto;
import cl.duoc.homemaster.producto.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Component
public class DatosIniciales implements CommandLineRunner {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public DatosIniciales(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        List<String> nombres = List.of("Semillas", "Packs", "Otros", "Ofertas");
        for (String nombre : nombres) {
            categorias.findByNombreIgnoreCase(nombre)
                .orElseGet(() -> categorias.save(new Categoria(nombre, "Productos de la categoría " + nombre)));
        }

        if (productos.count() == 0) {
            Categoria semillas = categoria("Semillas");
            Categoria packs = categoria("Packs");
            Categoria otros = categoria("Otros");
            Categoria ofertas = categoria("Ofertas");
            productos.saveAll(List.of(
                producto("Semillas de tomate", "Sobre de semillas para cultivo de tomate", "2490", "img/1.jpg", semillas, 40, "Nuevo"),
                producto("Semillas de zanahoria", "Semillas seleccionadas para huerto", "1890", "img/2.jpg", semillas, 35, null),
                producto("Semillas de lechuga", "Variedad para cultivo doméstico", "1790", "img/3.jpg", semillas, 45, null),
                producto("Semillas de cilantro", "Semillas para aromática de cocina", "1590", "img/7.jpg", semillas, 50, "Nuevo"),
                producto("Pack huerto familiar", "Selección de semillas para comenzar un huerto", "7990", "img/3.jpg", packs, 20, "Nuevo"),
                producto("Pack hortalizas", "Pack de variedades de hortalizas", "6990", "img/5.jpg", packs, 18, null),
                producto("Pack hierbas aromáticas", "Selección de hierbas para maceteros", "5990", "img/6.jpg", packs, 16, null),
                producto("Pack jardín", "Semillas para jardín y espacios verdes", "8990", "img/8.jpg", packs, 12, null),
                producto("Sustrato universal 5 L", "Sustrato para plantas de interior y exterior", "3290", "img/1.jpg", otros, 25, null),
                producto("Macetero plástico", "Macetero liviano para uso doméstico", "2490", "img/2.jpg", otros, 30, null),
                producto("Fertilizante orgánico", "Fertilizante para huertos y jardines", "4590", "img/3.jpg", otros, 22, null),
                producto("Guantes de jardinería", "Guantes reutilizables para jardinería", "2990", "img/7.jpg", otros, 28, null),
                producto("Oferta semillas de tomate", "Precio especial por tiempo limitado", "1990", "img/1.jpg", ofertas, 15, "Oferta"),
                producto("Oferta pack huerto", "Pack de huerto a precio promocional", "6490", "img/2.jpg", ofertas, 10, "Oferta"),
                producto("Oferta sustrato", "Sustrato universal en promoción", "2790", "img/7.jpg", ofertas, 14, "Oferta"),
                producto("Oferta macetero", "Macetero seleccionado en promoción", "1990", "img/8.jpg", ofertas, 12, "Oferta")
            ));
            return;
        }

        // Actualiza registros de relleno de la versión previa y completa las columnas nuevas al conservar H2.
        List<Producto> existentes = productos.findAll().stream()
            .sorted(Comparator.comparing(Producto::getId)).toList();
        List<String> nombresCatalogo = List.of("Semillas de tomate", "Semillas de zanahoria", "Semillas de lechuga", "Semillas de cilantro", "Pack huerto familiar", "Pack hortalizas", "Pack hierbas aromáticas", "Pack jardín", "Sustrato universal 5 L", "Macetero plástico", "Fertilizante orgánico", "Guantes de jardinería", "Oferta semillas de tomate", "Oferta pack huerto", "Oferta sustrato", "Oferta macetero");
        List<String> precios = List.of("2490", "1890", "1790", "1590", "7990", "6990", "5990", "8990", "3290", "2490", "4590", "2990", "1990", "6490", "2790", "1990");
        List<String> categoriasProducto = List.of("Semillas", "Semillas", "Semillas", "Semillas", "Packs", "Packs", "Packs", "Packs", "Otros", "Otros", "Otros", "Otros", "Ofertas", "Ofertas", "Ofertas", "Ofertas");
        for (int i = 0; i < existentes.size(); i++) {
            Producto p = existentes.get(i);
            if (p.getCategoria() == null) {
                String nombreCategoria = p.getCategoriaTexto();
                p.setCategoria(nombreCategoria == null ? categoria("Semillas") :
                    categorias.findByNombreIgnoreCase(nombreCategoria).orElse(categoria("Semillas")));
            }
            if (p.getStock() == null) p.setStock(20);
            boolean precioDeRelleno = p.getPrecio() == null || p.getPrecio().compareTo(new BigDecimal("100")) < 0;
            String nombre = p.getNombre() == null ? "" : p.getNombre().toLowerCase();
            boolean nombreDeRelleno = nombre.contains("lorem") || nombre.contains("quisque") || nombre.contains("praesent") || nombre.contains("nunc");
            if (i < nombresCatalogo.size() && (precioDeRelleno || nombreDeRelleno)) {
                p.setNombre(nombresCatalogo.get(i));
                p.setPrecio(new BigDecimal(precios.get(i)));
                p.setCategoria(categoria(categoriasProducto.get(i)));
                p.setStock(p.getStock() == 0 ? 20 : p.getStock());
                p.setDescripcion("Producto de jardinería disponible en Home Master Store.");
            }
        }
        productos.flush();
    }

    private Categoria categoria(String nombre) {
        return categorias.findByNombreIgnoreCase(nombre).orElseThrow();
    }

    private Producto producto(String nombre, String descripcion, String precio, String imagen,
                              Categoria categoria, int stock, String etiqueta) {
        Producto p = new Producto(nombre, new BigDecimal(precio), imagen, categoria, etiqueta, stock);
        p.setDescripcion(descripcion);
        return p;
    }
}
