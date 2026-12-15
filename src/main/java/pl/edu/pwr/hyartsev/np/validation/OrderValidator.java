package pl.edu.pwr.hyartsev.np.validation;

import org.apache.commons.lang3.StringUtils;
import pl.edu.pwr.hyartsev.np.model.OrderRequest;
import pl.edu.pwr.hyartsev.np.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Sprawdza poprawność danych zamówienia: imię i nazwisko nie mogą być puste,
 * klient ma od 1 do 9 zamówień, jednostka miary to g, kg, t, masa zamówień
 * musi nie przekraczać dwóch ton, a ilość zamówień musi być dodatnia.
 */
public class OrderValidator {

    private static final int MAX_PRODUCTS = 9;
    private static final double MAX_TOTAL_WEIGHT_IN_GRAMS = 2_000_000.0;

    public List<ValidationError> validate(OrderRequest orderRequest) {
        List<ValidationError> errors = new ArrayList<>();
        if (orderRequest == null) {
            errors.add(ValidationError.NO_ORDER);
            return errors;
        }

        if(orderRequest.getCustomerData() != null) {
            if (StringUtils.isBlank(orderRequest.getCustomerData().firstName())) {
                errors.add(ValidationError.EMPTY_FIRST_NAME);
            }
            if (StringUtils.isBlank(orderRequest.getCustomerData().lastName())) {
                errors.add(ValidationError.EMPTY_LAST_NAME);
            }
        } else {
            errors.add(ValidationError.NO_CUSTOMER);
        }
        if(orderRequest.getShoppingCart() != null) {
            List<Product> cart = orderRequest.getShoppingCart();
            if (cart.isEmpty()
                    || cart.size() > MAX_PRODUCTS) {
                errors.add(ValidationError.PRODUCTS_OUT_OF_RANGE);
            }

            double totalWeightInGrams = 0.0;
            for (Product product : cart) {
                if (product == null) {
                    errors.add(ValidationError.NO_PRODUCT);
                    break;
                }
                if (!Double.isFinite(product.quantity()) || product.quantity() <= 0.0) {
                    errors.add(ValidationError.NONPOSITIVE_QUANTITY);
                    break;
                }
                if(product.unit() == null) {
                    errors.add(ValidationError.NO_UNIT);
                    break;
                }

                double multiplierToGrams = getUnitMultiplierToGrams(product.unit());
                if (multiplierToGrams < 0) {
                    errors.add((ValidationError.UNRECOGNIZED_MEASUREMENT_UNIT));
                    break;
                }

                totalWeightInGrams += product.quantity() * multiplierToGrams;
            }

            if(totalWeightInGrams > MAX_TOTAL_WEIGHT_IN_GRAMS) {
                errors.add(ValidationError.TOO_HEAVY_ORDER);
            }
        } else {
            errors.add(ValidationError.NO_CART);
        }

        return errors;
    }

    /**
    * Wylicza mnożnik dla znalezienia masy w gramach i sprawdza jednostkę
    */
    private double getUnitMultiplierToGrams(String unit) {
        return switch (unit.trim().toLowerCase()) {
            case "g", "gram" -> 1.0;
            case "kg", "kilogram" -> 1_000.0;
            case "t", "tona" -> 1_000_000.0;
            default -> -1.0;
        };
    }


    public static String describe(List<ValidationError> errors) {
        return errors.stream().map(ValidationError::message).collect(Collectors.joining("; \n"));
    }

}
