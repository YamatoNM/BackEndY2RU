
package md.impact.ecommerce;

import md.impact.ecommerce.dtos.ProductResponse;
import md.impact.ecommerce.entities.Product;
import md.impact.ecommerce.repositories.CategoryRepository;
import md.impact.ecommerce.repositories.ProductRepository;
import md.impact.ecommerce.services.DiscountService;
import md.impact.ecommerce.services.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    ProductRepository productRepository;
    @Mock
    DiscountService discountService;
    @Mock
    CategoryService categoryService;

    ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, discountService, categoryService);
    }
    @Test
    void list_a_category_filter_at_the_database_not_in_java() {
        when(ProductRepository.findByCategoryIdOrderByNameAsc(2L)).thenReturn(List.of());
        productService.list(2L);

        verify(productRepository).findByCategoryIdOrderByNameAsc(2L);
        verify(productRepository, never()).findAll();
    }

    @Test
    void list_without_a_category_asks_the_repository_for_everything() {
        when(ProductRepository.findAllOrderByIdAsc()).thenReturn(List.of());
        productService.list(null);

        verify(productRepository).findAllOrderByIdAsc();
        verify(productRepository, never()).findByCategoryIdOrderByIdAsc(any());
    }
    @Test
    void list_maps_every_producy_through_the_discount_service() {
        Product p1 = mock(Product.class);
        Product p2 = mock(Product.class);
        when(p1.getPrice()).thenReturn(new BigDecimal("100.00"));
        when(p2.getPrice()).thenReturn(new BigDecimal("200.00"));
        when(productRepository.findAllOrderByIdAsc()).thenReturn(List.of(p1, p2));
        when(discountService.finalPrice(p1)).thenReturn(new BigDecimal("85.00"));
        when(discountService.finalPrice(p2)).thenReturn(new BigDecimal("50.00"));

        List<ProductResponse> result = productService.list(null);
        assertThat(result).hasSize(2);
        assertThat(result.get(0).price()).isEqualByComparingTo("85.00");
        assertThat(result.get(1).price()).isEqualByComparingTo("50.00");
    }
    @Test
    void create_with_an_unknown_category_before_touching_the_repository() {
        var req = new ProductRequest("WirelessMouse", 
        "2.4Ghz", 
        new BigDecimal("25.00"),
        25,
        2L,
        null);
        Categoty category = mock(Category.class);
        //when(categoryService.findById(2L)).thenReturn(Optional.of(category));
        //when(categoryService.findById(1L)).thenReturn(Optional.empty());
    }
}