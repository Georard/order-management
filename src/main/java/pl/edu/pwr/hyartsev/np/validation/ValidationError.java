package pl.edu.pwr.hyartsev.np.validation;

/** Możliwe błędy walidacji danych zamówienia. */
public enum ValidationError {
    NO_ORDER("nie znaleziono zamówienia"),
    NO_CUSTOMER("do zamówienia musi być przydzielony klient"),
    EMPTY_FIRST_NAME("imię zamawiającego nie może być puste"),
    EMPTY_LAST_NAME("nazwisko zamawiającego nie może być puste"),
    NO_CART("nie znaleziono koszyka"),
    PRODUCTS_OUT_OF_RANGE("żądanie złożenia zamówienia musi posiadać od 1 do 9 produktów"),
    NO_PRODUCT("nie znaleziono produktu"),
    NONPOSITIVE_QUANTITY("ilość każdego z zamawianych produktów musi być liczbą dodatnią"),
    NO_UNIT("brak jednostki miary"),
    UNRECOGNIZED_MEASUREMENT_UNIT("jednostką miary każdego z produktów musi być" +
            " gram, kilogram lub tona (czy skrócono g, kg lub t)"),
    TOO_HEAVY_ORDER("całkowita ilość wszystkich zamawianych produktów musi nie przekraczać 2 ton")
    ;

    private final String message;

    ValidationError(String message) {
        this.message = message;
    }

    public String message(){
        return message;
    }

}
