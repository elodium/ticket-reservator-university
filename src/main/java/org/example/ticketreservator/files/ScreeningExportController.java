package org.example.ticketreservator.files;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/export")
class ScreeningExportController {
    private final ExportService exports;
    private final FileDownload downloads;

    ScreeningExportController(ExportService exports, FileDownload downloads) {
        this.exports = exports;
        this.downloads = downloads;
    }

    @GetMapping("/screenings")
    public ResponseEntity<byte[]> export(@RequestParam String format, @RequestParam(required = false) Long filmId,
                                         @RequestParam(required = false) LocalDate date) {
        return downloads.attachment("screenings", format, exports.exportScreenings(filmId, date));
    }
}
