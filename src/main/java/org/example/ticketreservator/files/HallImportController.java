package org.example.ticketreservator.files;

import java.io.IOException;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/import")
class HallImportController {
    private final HallImportService service;
    private final HallFileReader reader;

    HallImportController(HallImportService service, HallFileReader reader) {
        this.service = service;
        this.reader = reader;
    }

    @PostMapping(path = "/halls", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public HallImportService.Result upload(@RequestParam("file") MultipartFile[] file) throws IOException {
        if (file.length != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected exactly one file");
        }
        return service.create(reader.read(file[0]));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail handleInvalidUpload(ResponseStatusException exception) {
        return exception.getBody();
    }
}
