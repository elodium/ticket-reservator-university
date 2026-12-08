package org.example.ticketreservator.files;

import java.util.List;

import org.example.ticketreservator.seat.SeatRequest;
import com.fasterxml.jackson.annotation.JsonRootName;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("halls")
record HallFile(@JacksonXmlElementWrapper(useWrapping = false)
                @JacksonXmlProperty(localName = "hall") List<HallEntry> halls) {

    static class HallEntry {
        public String name;

        @JacksonXmlElementWrapper(localName = "seats")
        @JacksonXmlProperty(localName = "seat")
        public List<SeatRequest> seats;

        HallEntry() {
        }

        HallEntry(String name, List<SeatRequest> seats) {
            this.name = name;
            this.seats = seats;
        }
    }
}
