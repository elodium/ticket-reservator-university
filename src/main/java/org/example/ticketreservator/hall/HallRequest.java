package org.example.ticketreservator.hall;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HallRequest(@NotBlank @Size(max = 255) String name) {

}
