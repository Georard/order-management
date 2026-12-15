package pl.edu.pwr.hyartsev.np.validation;

import com.github.nylle.javafixture.Fixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.edu.pwr.hyartsev.np.model.CustomerData;
import pl.edu.pwr.hyartsev.np.model.OrderRequest;
import pl.edu.pwr.hyartsev.np.model.Product;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderValidatorTest {
    private final Fixture fixture = new Fixture();
    private OrderValidator validator;

    @BeforeEach
    void setUp() {
        validator = new OrderValidator();
    }

    /**
     * Tworzy poprawne zamówienie z losowymi danymi klienta i kodami produktów z JavaFixture.
     */
    private OrderRequest createValidOrder() {
        return fixture.build(OrderRequest.class)
                .with("shoppingCart", List.of(
                        new Product(fixture.create(String.class), 543.2, "g"),
                        new Product(fixture.create(String.class), 19.8, "kg"),
                        new Product(fixture.create(String.class), 1.1, "t")
                ))
                .create();
    }

    @Test
    @DisplayName("Poprawne zamówienie nie ma błędów")
    void validate_validOrder_shouldReturnNoErrors() {
        // ARRANGE
        OrderRequest order = createValidOrder();

        // ACT
        List<ValidationError> errors = validator.validate(order);

        // ASSERT
        assertTrue(errors.isEmpty(), "Oczekiwano: brak błędów; otrzymano: " + errors);
    }

    @Test
    @DisplayName("Null jako zamówienie powinno zwracać NO_ORDER")
    void validate_nullOrder_shouldReturnNoOrderError() {
        // arrange and act
        List<ValidationError> errors = validator.validate(null);

        // assert
        assertTrue(errors.contains(ValidationError.NO_ORDER));
    }

    @Test
    @DisplayName("Null jako klient zamówienia jest błędem")
    void validate_nullCustomer_shouldReturnNoCustomerError() {
        // arrange
        OrderRequest orderRequest = fixture.build(OrderRequest.class)
                .with("customerData", null)
                .create();
        // act
        List<ValidationError> errors = validator.validate(orderRequest);

        // assert
        assertTrue(errors.contains(ValidationError.NO_CUSTOMER));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n"})
    @DisplayName("Puste imię klienta jest błędem")
    void validate_blankName_shouldReturnEmptyFirstNameError(String blankFirstName) {

        CustomerData randomCustomer = fixture.build(CustomerData.class)
                .with("firstName", blankFirstName)
                .create();
        OrderRequest orderRequest = createValidOrder();
        orderRequest.setCustomerData(randomCustomer);

        List<ValidationError> errors = validator.validate(orderRequest);

        assertTrue(errors.contains(ValidationError.EMPTY_FIRST_NAME));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n"})
    @DisplayName("Puste nazwisko klienta jest błędem")
    void validate_blankLastName_shouldReturnEmptyLastNameError(String blankLastName) {

        OrderRequest order = createValidOrder();
        CustomerData randomCustomer = fixture.build(CustomerData.class)
                .with("lastName", blankLastName)
                .create();
        order.setCustomerData(randomCustomer);

        List<ValidationError> errors = validator.validate(order);

        assertTrue(errors.contains(ValidationError.EMPTY_LAST_NAME));
    }

    @Test
    @DisplayName("Pusty koszyk jest błędem")
    void validate_emptyCart_shouldReturnProductsOutOfRangeError() {

        OrderRequest order = fixture.build(OrderRequest.class)
                .with("shoppingCart", Collections.emptyList())
                .create();

        List<ValidationError> errors = validator.validate(order);

        assertTrue(errors.contains(ValidationError.PRODUCTS_OUT_OF_RANGE));
    }

    @Test
    @DisplayName("Koszyk z 9 produktami powinien być poprawny")
    void validate_nineProducts_shouldBeValid() {

        OrderRequest order = createValidOrder();
        List<Product> products = fixture.build(Product.class)
                .with("quantity", 1.0)
                .with("unit", "kg")
                .createMany(9).toList();
        order.setShoppingCart(products);

        List<ValidationError> errors = validator.validate(order);

        assertTrue(errors.isEmpty());
    }

    @Test
    @DisplayName("Koszyk z 10 i więcej produktami jest błędem")
    void validate_tenProducts_shouldReturnProductsOutOfRangeError() {

        OrderRequest order = createValidOrder();
        List<Product> products = fixture.build(Product.class)
                .with("quantity", 1.0)
                .with("unit", "kg")
                .createMany(10).toList();
        order.setShoppingCart(products);

        List<ValidationError> errors = validator.validate(order);

        assertTrue(errors.contains(ValidationError.PRODUCTS_OUT_OF_RANGE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"g", "gram", "GrAm", "kg", "kilogram", "KiLoGrAm", "t", "tona", "ToNa"})
    @DisplayName("Wszystkie dozwolone jednostki powinny być akceptowane")
    void validate_validUnits_shouldBeValid(String unit) {
        OrderRequest order = createValidOrder();
        order.setShoppingCart(List.of(
                new Product(fixture.create(String.class), 1.5, unit)
        ));

        List<ValidationError> errors = validator.validate(order);

        assertTrue(errors.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"pcs", "l", "ml", "lb", ""})
    @DisplayName("Nierozpoznana jednostka miary jest błędem")
    void validate_invalidUnit_shouldReturnUnrecognizedUnitError(String invalidUnit) {
        OrderRequest order = createValidOrder();
        order.setShoppingCart(List.of(
                new Product(fixture.create(String.class), 2.0, invalidUnit)
        ));

        List<ValidationError> errors = validator.validate(order);

        assertTrue(errors.contains(ValidationError.UNRECOGNIZED_MEASUREMENT_UNIT));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -0.01, -100.0})
    @DisplayName("Niedodatnia ilość produktu jest błędem")
    void validate_nonPositiveQuantity_shouldReturnNonPositiveQuantityError(double invalidQuantity) {
        OrderRequest order = createValidOrder();
        order.setShoppingCart(List.of(
                new Product(fixture.create(String.class), invalidQuantity, "kg")
        ));

        List<ValidationError> errors = validator.validate(order);

        assertTrue(errors.contains(ValidationError.NONPOSITIVE_QUANTITY));
    }

    @Test
    @DisplayName("Całkowita masa równa dokładnie 2 tonom powinna być poprawna")
    void validate_exactTwoTons_shouldBeValid() {
        OrderRequest order = createValidOrder();
        order.setShoppingCart(List.of(
                new Product(fixture.create(String.class), 1.0, "t"),
                new Product(fixture.create(String.class), 999.0, "kg"),
                new Product(fixture.create(String.class), 1000.0, "g")
        ));

        List<ValidationError> errors = validator.validate(order);

        assertTrue(errors.isEmpty());
    }

    @Test
    @DisplayName("Całkowita masa przekraczająca 2 tony jest błędem")
    void validate_overTwoTons_shouldReturnTooHeavyOrderError() {
        OrderRequest order = createValidOrder();
        order.setShoppingCart(List.of(
                new Product(fixture.create(String.class), 1.0, "t"),
                new Product(fixture.create(String.class), 1000.0, "kg"),
                new Product(fixture.create(String.class), 1.0, "g")
        ));

        List<ValidationError> errors = validator.validate(order);

        assertTrue(errors.contains(ValidationError.TOO_HEAVY_ORDER));
    }
}
