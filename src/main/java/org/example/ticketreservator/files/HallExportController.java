package org.example.ticketreservator.files;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/export")
class HallExportController {
    private final ExportService exports;
    private final FileDownload downloads;

    HallExportController(ExportService exports, FileDownload downloads) {
        this.exports = exports;
        this.downloads = downloads;
    }

    @GetMapping("/halls")
    public ResponseEntity<byte[]> export(@RequestParam String format) {
        return downloads.attachment("halls", format, exports.exportHalls());
    }
}
