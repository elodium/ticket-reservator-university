package org.example.ticketreservator.files;

import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.xml.XmlMapper;

@Component
class FileDownload {
    private final JsonMapper json;
    private final XmlMapper xml = XmlMapper.builder().build();

    FileDownload(JsonMapper json) {
        this.json = json;
    }

    ResponseEntity<byte[]> attachment(String basename, String format, Object document) {
        MediaType type = switch (format) {
            case "json" -> MediaType.APPLICATION_JSON;
            case "xml" -> MediaType.APPLICATION_XML;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected format=json or format=xml");
        };
        var mapper = format.equals("json") ? json : xml;
        return ResponseEntity.ok().contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(basename + "." + format).build().toString())
                .body(mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(document));
    }
}
