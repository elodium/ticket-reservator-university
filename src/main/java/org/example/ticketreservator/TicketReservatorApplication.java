package org.example.ticketreservator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;


@SpringBootApplication
public class TicketReservatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketReservatorApplication.class, args);
    }

}
