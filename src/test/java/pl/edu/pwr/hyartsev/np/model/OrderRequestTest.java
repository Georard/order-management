package pl.edu.pwr.hyartsev.np.model;

import com.github.nylle.javafixture.Fixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class OrderRequestTest {
    private Fixture fixture;

    @BeforeEach
    void setUp() {
        fixture = new Fixture();
    }

    @Test
    @DisplayName("Powinien wygenerować poprawny numer zamówienia zgodny z przyjętym formatem")
    void assignDeterministicOrderNumber_validOrder_shouldMatchExpectedFormat() {
        // Arrange
        CustomerData customer = new CustomerData("Korneli", "Eliso", "korneli.eliso@gmail.com", "88005553535");
        List<Product> cart = List.of(
                new Product("57FYUF795JI", 2.0, "g"),
                new Product("8305BUCR7495", 1.25, "t"),
                new Product("305UFO305GOE", 3.0, "kg")
        );

        OrderRequest order = new OrderRequest();
        order.setCustomerData(customer);
        order.setShoppingCart(cart);

        String expectedHex = Integer.toHexString(Objects.hash(customer, cart)).toUpperCase();
        String expectedOrderNumber = "ORDER-KE_3_" + expectedHex;

        // Act
        order.assignDeterministicOrderNumber();

        // Assert
        assertEquals(expectedOrderNumber, order.getOrderNumber());
    }

    @Test
    @DisplayName("Powinien nadawać identyczny numer dla dwóch różnych obiektów z tymi samymi danymi (determinizm)")
    void assignDeterministicOrderNumber_identicalData_shouldProduceSameOrderNumber() {
        // Arrange
        CustomerData customer = fixture.create(CustomerData.class);
        List<Product> cart = List.of(
                new Product(fixture.create(String.class), 10.0, "kg"),
                new Product(fixture.create(String.class), 500.0, "g")
        );

        OrderRequest firstOrder = new OrderRequest();
        firstOrder.setCustomerData(new CustomerData(
                customer.firstName(),
                customer.lastName(),
                customer.email(),
                customer.phoneNumber()
        ));
        firstOrder.setShoppingCart(List.copyOf(cart));

        OrderRequest secondOrder = new OrderRequest();
        secondOrder.setCustomerData(new CustomerData(
                customer.firstName(),
                customer.lastName(),
                customer.email(),
                customer.phoneNumber()
        ));
        secondOrder.setShoppingCart(List.copyOf(cart));

        // Act
        firstOrder.assignDeterministicOrderNumber();
        secondOrder.assignDeterministicOrderNumber();

        // Assert
        assertNotNull(firstOrder.getOrderNumber());
        assertEquals(firstOrder.getOrderNumber(), secondOrder.getOrderNumber());
    }

    @Test
    @DisplayName("Wielokrotne wywołanie na tym samym zamówieniu powinno zwracać ten sam numer")
    void assignDeterministicOrderNumber_calledMultipleTimes_shouldBeIdempotent() {
        // Arrange
        OrderRequest order = new OrderRequest();
        order.setCustomerData(fixture.create(CustomerData.class));
        order.setShoppingCart(List.of(new Product("2342fElR9483", 2.5, "kg")));

        // Act
        order.assignDeterministicOrderNumber();
        String firstCallResult = order.getOrderNumber();

        order.assignDeterministicOrderNumber();
        String secondCallResult = order.getOrderNumber();

        // Assert
        assertEquals(firstCallResult, secondCallResult);
    }

    @Test
    @DisplayName("Zmiana danych zamówienia powinna wygenerować inny numer")
    void assignDeterministicOrderNumber_differentCart_shouldProduceDifferentOrderNumber() {
        // Arrange
        CustomerData customer = fixture.create(CustomerData.class);

        OrderRequest firstOrder = new OrderRequest();
        firstOrder.setCustomerData(customer);
        firstOrder.setShoppingCart(List.of(new Product("PROD-1", 1.0, "kg")));

        OrderRequest secondOrder = new OrderRequest();
        secondOrder.setCustomerData(customer);
        secondOrder.setShoppingCart(List.of(new Product("PROD-2", 1.0, "kg")));

        // Act
        firstOrder.assignDeterministicOrderNumber();
        secondOrder.assignDeterministicOrderNumber();

        // Assert
        assertNotEquals(firstOrder.getOrderNumber(), secondOrder.getOrderNumber());
    }

    @Test
    @DisplayName("Powinien obsłużyć brak klienta i pusty koszyk (null) bez rzucania wyjątku")
    void assignDeterministicOrderNumber_nullFields_shouldGenerateFallbackFormat() {
        // Arrange
        OrderRequest emptyOrder = new OrderRequest();
        String expectedHex = Integer.toHexString(Objects.hash(null, null)).toUpperCase();

        // Act
        emptyOrder.assignDeterministicOrderNumber();

        // Assert
        assertEquals("ORDER-_0_" + expectedHex, emptyOrder.getOrderNumber());
    }
}
