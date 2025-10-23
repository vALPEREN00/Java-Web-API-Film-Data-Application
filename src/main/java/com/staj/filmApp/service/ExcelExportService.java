package com.staj.filmApp.service;

import com.staj.filmApp.model.Movie;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class ExcelExportService {

    public void exportMoviesToExcel(HttpServletResponse response, List<Movie> movies) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Filmler");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"IMDB ID", "Başlık", "Yıl", "Yaş Sınırı", "Çıkış Tarihi", "Süre", "Tür", "Yönetmen"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            int rowNum = 1;
            for (Movie movie : movies) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(movie.getImdbID());
                row.createCell(1).setCellValue(movie.getTitle());
                row.createCell(2).setCellValue(movie.getYear());
                row.createCell(3).setCellValue(movie.getRated());
                row.createCell(4).setCellValue(movie.getReleased());
                row.createCell(5).setCellValue(movie.getRuntime());
                row.createCell(6).setCellValue(movie.getGenre());
                row.createCell(7).setCellValue(movie.getDirector());
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=filmler.xlsx");
            workbook.write(response.getOutputStream());
        }
    }
}
