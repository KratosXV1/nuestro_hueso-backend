package cl.nuestrohueso.ms_productos.config;

import cl.nuestrohueso.ms_productos.model.Categoria;
import cl.nuestrohueso.ms_productos.model.Producto;
import cl.nuestrohueso.ms_productos.repository.CategoriaRepository;
import cl.nuestrohueso.ms_productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            Categoria gatos = categoriaRepository.save(Categoria.builder()
                    .nombre("Gatos")
                    .descripcion("Alimentos, arenas sanitarias y accesorios para gatos")
                    .build());

            Categoria perros = categoriaRepository.save(Categoria.builder()
                    .nombre("Perros")
                    .descripcion("Alimentos, snacks y cuidado para perros")
                    .build());

            productoRepository.save(Producto.builder()
                    .codigo("GAT-001")
                    .nombre("Arena Sanitaria Gato 5kg")
                    .descripcion("Arena aglomerante de alta absorción y control de olores.")
                    .precio(8990)
                    .stock(15)
                    .stockCritico(4)
                    .imagenUrl("/img/arena.png")
                    .activo(true)
                    .categoria(gatos)
                    .build());

            productoRepository.save(Producto.builder()
                    .codigo("PER-001")
                    .nombre("Alimento Perro Adulto 15kg")
                    .descripcion("Nutrición balanceada con proteínas seleccionadas.")
                    .precio(29990)
                    .stock(8)
                    .stockCritico(3)
                    .imagenUrl("/img/comida_perro.png")
                    .activo(true)
                    .categoria(perros)
                    .build());

            productoRepository.save(Producto.builder()
                    .codigo("PER-002")
                    .nombre("Snack Dental Canino")
                    .descripcion("Snack diario para la higiene bucal de tu perro.")
                    .precio(4500)
                    .stock(25)
                    .stockCritico(5)
                    .imagenUrl("/img/snack.png")
                    .activo(true)
                    .categoria(perros)
                    .build());

            productoRepository.save(Producto.builder()
                    .codigo("GAT-002")
                    .nombre("Alimento Gato Esterilizado 3kg")
                    .descripcion("Control de peso y salud urinaria para gatos.")
                    .precio(15990)
                    .stock(12)
                    .stockCritico(4)
                    .imagenUrl("/img/comida_gato.png")
                    .activo(true)
                    .categoria(gatos)
                    .build());
        }
    }
}