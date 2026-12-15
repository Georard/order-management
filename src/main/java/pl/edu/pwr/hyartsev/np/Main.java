package pl.edu.pwr.hyartsev.np;


import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.lang3.StringUtils;
import pl.edu.pwr.hyartsev.np.config.ConfigLoader;
import pl.edu.pwr.hyartsev.np.io.OrderReader;
import pl.edu.pwr.hyartsev.np.model.OrderRequest;
import pl.edu.pwr.hyartsev.np.validation.OrderValidator;
import pl.edu.pwr.hyartsev.np.validation.ValidationError;

import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {

            ConfigLoader configLoader = new ConfigLoader();
            String ordersDirectory = configLoader.getOrdersDirectory();

            OrderReader orderReader = new OrderReader();
            OrderValidator orderValidator = new OrderValidator();
            List<Path> jsonFiles = orderReader.findJsonFiles(ordersDirectory);


            for (Path jsonFile : jsonFiles) {
                OrderRequest order = orderReader.readOrder(jsonFile);

                List<ValidationError> errors = orderValidator.validate(order);
                if (!errors.isEmpty()) {
                    System.out.println("Plik: " + jsonFile.getFileName() + " BŁĄD: " + OrderValidator.describe(errors));
                    continue;
                }

                order.assignDeterministicOrderNumber();

                System.out.println("Plik: " + jsonFile.getFileName() + " -> indywidualny numer zamówienia: " + order.getOrderNumber());
            }

        } catch (ConfigurationException e) {
            throw new RuntimeException("Nie udalo sie wczytac konfiguracji: " + e.getMessage(), e);
        }
    }
}
