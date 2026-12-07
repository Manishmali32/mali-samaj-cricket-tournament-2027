package com.malisamaj.tournament.service;

import com.malisamaj.tournament.dto.AdminDtos.AdminPlayer;
import com.malisamaj.tournament.exception.ApiException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/** Builds the .xlsx file for the admin "Export to Excel" button. */
@Service
public class ExcelExportService {

    private static final String[] HEADERS = {
            "Registration No", "Full Name", "Mobile", "Date of Birth", "Email", "Address", "City",
            "T-shirt Size", "Playing Role", "Batting Style", "Bowling Style",
            "Registration Status", "Payment Status", "Payment Reference", "Auction Eligibility", "Registered On"
    };

    public byte[] export(List<AdminPlayer> players) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Players");

            Font bold = workbook.createFont();
            bold.setBold(true);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(bold);

            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 22 * 256);
            }
            sheet.setColumnWidth(5, 40 * 256); // address

            int rowNumber = 1;
            for (AdminPlayer p : players) {
                String[] values = {
                        p.registrationNumber(), p.fullName(), p.mobile(), String.valueOf(p.dateOfBirth()),
                        p.email(), p.address(), p.city(), String.valueOf(p.tshirtSize()),
                        String.valueOf(p.playingRole()), String.valueOf(p.battingStyle()),
                        String.valueOf(p.bowlingStyle()), String.valueOf(p.registrationStatus()),
                        String.valueOf(p.paymentStatus()), p.paymentReference(),
                        String.valueOf(p.auctionEligibility()), String.valueOf(p.registeredAt())
                };
                Row row = sheet.createRow(rowNumber++);
                for (int i = 0; i < values.length; i++) {
                    row.createCell(i).setCellValue(safe(values[i]));
                }
            }
            sheet.createFreezePane(0, 1);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create the Excel file.");
        }
    }

    /**
     * Excel treats text that starts with = + - @ as a formula. A player could type such text into the
     * registration form, so it is neutralised with a leading apostrophe ("CSV/formula injection").
     */
    private String safe(String value) {
        if (value == null || value.equals("null")) {
            return "";
        }
        char first = value.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
            return "'" + value;
        }
        return value;
    }
}
