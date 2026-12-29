package com.errday.junit.chapter3.part9;

import jakarta.inject.Inject;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.EmptyAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(ArquillianExtension.class)
public class FlightWithPassengerTest {

    @Deployment
    public static JavaArchive createDeployment() {
        return ShrinkWrap.create(JavaArchive.class)
                .addClasses(Flight.class, Passenger.class, FlightProducer.class, FlightBuilderUtil.class)
                .addAsManifestResource(EmptyAsset.INSTANCE, "beans.xml");
    }

    @Inject
    private Flight flight;

    @Test
    void numberOfSeatsCannotBeExceeded() {
        assertThat(flight.getNumberOfPassengers()).isEqualTo(20);
        assertThatThrownBy(() -> flight.addPassenger(new Passenger("1", "Michael Johnson")))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void addRemovePassengers() {
        flight.setSeats(21);
        Passenger additionalPassenger = new Passenger("2", "Michael Johnson");

        flight.addPassenger(additionalPassenger);
        assertThat(flight.getNumberOfPassengers()).isEqualTo(21);

        flight.removePassenger(additionalPassenger);
        assertThat(flight.getNumberOfPassengers()).isEqualTo(20);
    }
}
