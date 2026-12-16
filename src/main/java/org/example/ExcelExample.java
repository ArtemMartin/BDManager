package org.example;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class ExcelExample {
    static final String fileName = "List_targets.xlsx";

    public static void generateExcel(List<Cel> data) {
        // Создаем книгу и лист
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Список координат целей");

            // Создаем шрифт
            Font headerFont = workbook.createFont();
            headerFont.setFontHeightInPoints((short) 18);
            headerFont.setBold(true);
            headerFont.setFontName("Bahnschrift Light");

            // Создаем стиль для заголовка
            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setAlignment(HorizontalAlignment.CENTER);
            headerCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            // Отступы (инденты) по 2 символа слева и справа
            headerCellStyle.setIndention((short) 2);
            headerCellStyle.setBorderTop(BorderStyle.THIN);
            headerCellStyle.setBorderBottom(BorderStyle.THIN);
            headerCellStyle.setBorderLeft(BorderStyle.THIN);
            headerCellStyle.setBorderRight(BorderStyle.THIN);

            // Создаем стиль для данных
            Font dataFont = workbook.createFont();
            dataFont.setFontHeightInPoints((short) 16);
            dataFont.setFontName("Bahnschrift Light");

            CellStyle dataCellStyle = workbook.createCellStyle();
            dataCellStyle.setFont(dataFont);
            dataCellStyle.setAlignment(HorizontalAlignment.CENTER);
            dataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataCellStyle.setIndention((short) 2);
            dataCellStyle.setBorderTop(BorderStyle.THIN);
            dataCellStyle.setBorderBottom(BorderStyle.THIN);
            dataCellStyle.setBorderLeft(BorderStyle.THIN);
            dataCellStyle.setBorderRight(BorderStyle.THIN);
            //dataCellStyle.setWrapText(true);

            //для шестой колонки
            CellStyle dataCellStyle2 = workbook.createCellStyle();
            dataCellStyle2.setFont(dataFont);
            dataCellStyle2.setAlignment(HorizontalAlignment.LEFT);
            dataCellStyle2.setVerticalAlignment(VerticalAlignment.CENTER);
            dataCellStyle2.setIndention((short) 2);
            dataCellStyle2.setBorderTop(BorderStyle.THIN);
            dataCellStyle2.setBorderBottom(BorderStyle.THIN);
            dataCellStyle2.setBorderLeft(BorderStyle.THIN);
            dataCellStyle2.setBorderRight(BorderStyle.THIN);
            dataCellStyle2.setWrapText(true);

            // Заголовок
            Row headerRow2 = sheet.createRow(0);
            String[] headers2 = {"  К-во целей: ", String.valueOf(data.size())};
            for (int i = 0; i < headers2.length; i++) {
                Cell cell = headerRow2.createCell(i);
                cell.setCellValue(headers2[i]);
                cell.setCellStyle(headerCellStyle);
            }

            Row headerRow = sheet.createRow(1);
            String[] headers = {" Номер цели", "Характер", "Статус", " X", " Y", " h", "Описание"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerCellStyle);
            }


            // Данные
            int rowNum = 2;
            for (Cel cel : data) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(cel.getName());
                row.createCell(1).setCellValue(String.valueOf(cel.getHar()));
                row.createCell(2).setCellValue(String.valueOf(cel.getSta()));
                row.createCell(3).setCellValue("   " + cel.getX());
                row.createCell(4).setCellValue("   " + cel.getY());
                row.createCell(5).setCellValue("   " + cel.getH());
                row.createCell(6).setCellValue("   " + cel.getOpisanie());

                // Применяем стиль ко всем ячейкам строки
                for (int i = 0; i < 7; i++) {
                    row.getCell(i).setCellStyle(dataCellStyle);
                }
                row.getCell(6).setCellStyle(dataCellStyle2);

            }

            // Автоподбор ширины столбцов (опционально, но красиво)
            for (int i = 0; i < 7; i++) {
                sheet.autoSizeColumn(i);
            }
            sheet.setColumnWidth(6, 130*256);

            // Запись в файл
            try (FileOutputStream fileOut = new FileOutputStream(fileName)) {
                workbook.write(fileOut);
            } catch (Exception ex) {
                Logger.getLogger(ExcelExample.class.getName()).info(ex.getMessage());
            }
            System.out.println("Файл успешно создан: " + fileName);
        } catch (Exception e) {
            Logger.getLogger(ExcelExample.class.getName()).info(e.getMessage());
        }
    }
}