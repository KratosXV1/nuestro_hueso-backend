package cl.nuestrohueso.ms_ventas.client;

import cl.nuestrohueso.ms_ventas.dto.ProductoRemotoDTO;
import cl.nuestrohueso.ms_ventas.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class ProductosClient {

    private final RestClient restClient;

    public ProductosClient(@Value("${productos.service.url}") String productosUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(productosUrl)
                .build();
    }

    public ProductoRemotoDTO obtenerProducto(Long productoId) {
        try {
            return restClient.get()
                    .uri("/api/v1/productos/{id}", productoId)
                    .retrieve()
                    .body(ProductoRemotoDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new BusinessException(HttpStatus.NOT_FOUND,
                    "El producto con ID " + productoId + " no existe en el catálogo");
        } catch (ResourceAccessException e) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo conectar con ms-productos (puerto 8082)");
        }
    }

    public void ajustarStock(Long productoId, int cantidad, String bearerToken) {
        try {
            restClient.patch()
                    .uri("/api/v1/productos/{id}/stock", productoId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("cantidad", cantidad))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Conflict e) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Stock insuficiente para el producto ID " + productoId);
        } catch (HttpClientErrorException.BadRequest e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Producto inactivo o solicitud de stock inválida para ID " + productoId);
        } catch (ResourceAccessException e) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo conectar con ms-productos para actualizar el stock");
        }
    }
}