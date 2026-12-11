import { http, queryString } from './http';
import type { FileFormat, HallImportResult, ScreeningFilter } from './types';

export const fileApi = {
  exportHalls: (format: FileFormat) =>
    http.download(`/api/admin/export/halls${queryString({ format })}`, `halls.${format}`),
  exportScreenings: (format: FileFormat, filter: ScreeningFilter) =>
    http.download(`/api/admin/export/screenings${queryString({ format, ...filter })}`, `screenings.${format}`),
  importHalls: (file: File) => {
    const form = new FormData();
    form.append('file', file);
    return http.upload<HallImportResult>('/api/admin/import/halls', form);
  },
};
