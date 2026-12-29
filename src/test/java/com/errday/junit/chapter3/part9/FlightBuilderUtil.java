package com.errday.junit.chapter3.part9;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class FlightBuilderUtil {
    private FlightBuilderUtil() {}

    public static Flight buildFlightFromCsv() throws IOException {
        Flight flight = new Flight("AA1234", 20);

        try (BufferedReader reader = new BufferedReader(new FileReader("src/test/resources/flights_information.csv"))) {
            String line = null;

            do {
                line = reader.readLine();
                if (line != null) {
                    String[] parts = line.split(";");
                    Passenger passenger = new Passenger(parts[0].trim(), parts[1].trim());
                    flight.addPassenger(passenger);
                }
            } while (line != null);
        }

        return flight;
    }
}
