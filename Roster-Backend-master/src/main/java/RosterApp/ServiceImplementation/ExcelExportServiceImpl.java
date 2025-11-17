package RosterApp.ServiceImplementation;

import RosterApp.Modal.*;
import RosterApp.Repository.RosterEntryRepository;
import RosterApp.Repository.RosterRepository;
import RosterApp.Service.ExcelExportService;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.*;

@Service
public class ExcelExportServiceImpl implements ExcelExportService {

    private final RosterRepository rosterRepository;
    private final RosterEntryRepository rosterEntryRepository;

    public ExcelExportServiceImpl(RosterRepository rosterRepository,
                                  RosterEntryRepository rosterEntryRepository) {
        this.rosterRepository = rosterRepository;
        this.rosterEntryRepository = rosterEntryRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public byte[] exportMonthly(Integer year, Integer month) {

        Roster roster = rosterRepository.findByYearAndMonth(year, month)
                .orElseThrow(() -> new NoSuchElementException("No roster for " + year + "-" + month));

        List<RosterEntry> entries = rosterEntryRepository.findByRosterId(roster.getId());
        entries.sort(Comparator.comparing(RosterEntry::getDate).thenComparing(RosterEntry::getShift));

        try (XSSFWorkbook wb = new XSSFWorkbook()) {

            XSSFSheet sheet = wb.createSheet("Roster-" + year + "-" + month);

            // ===== HEADER STYLE =====
            CellStyle redHeader = wb.createCellStyle();
            redHeader.setFillForegroundColor(IndexedColors.RED.getIndex());
            redHeader.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            redHeader.setAlignment(HorizontalAlignment.CENTER);
            redHeader.setVerticalAlignment(VerticalAlignment.CENTER);
            redHeader.setBorderBottom(BorderStyle.THIN);
            redHeader.setBorderTop(BorderStyle.THIN);
            redHeader.setBorderLeft(BorderStyle.THIN);
            redHeader.setBorderRight(BorderStyle.THIN);

            Font whiteFont = wb.createFont();
            whiteFont.setBold(true);
            whiteFont.setColor(IndexedColors.WHITE.getIndex());
            redHeader.setFont(whiteFont);

            // ===== BODY STYLE (VISIBLE BLACK TEXT) =====
            CellStyle body = wb.createCellStyle();
            Font blackFont = wb.createFont();
            blackFont.setColor(IndexedColors.BLACK.getIndex());
            body.setFont(blackFont);
            body.setBorderBottom(BorderStyle.THIN);
            body.setBorderTop(BorderStyle.THIN);
            body.setBorderLeft(BorderStyle.THIN);
            body.setBorderRight(BorderStyle.THIN);

            // ===== HEADER ROWS =====
            Row r0 = sheet.createRow(0);
            Row r1 = sheet.createRow(1);

            // Left-side headers
            Cell c0 = r0.createCell(0);
            c0.setCellValue("Date");
            c0.setCellStyle(redHeader);

            Cell c1 = r0.createCell(1);
            c1.setCellValue("Day");
            c1.setCellStyle(redHeader);

            // Shift headers (6 columns each)
            String[] shiftTitles = {
                    "Morning (11:30 AM - 07:30 PM IST)",
                    "Evening (07:30 PM - 03:30 AM IST)",
                    "Night (03:30 AM - 11:30 AM IST)"
            };

            int colStart = 2;
            for (String title : shiftTitles) {

                sheet.addMergedRegion(new CellRangeAddress(0, 0, colStart, colStart + 5));

                Cell header = r0.createCell(colStart);
                header.setCellValue(title);
                header.setCellStyle(redHeader);

                // Staff columns
                String[] staffCols = {"Staff 1", "Staff 2", "Staff 3", "Staff 4", "Staff 5", "Backup"};

                for (int i = 0; i < staffCols.length; i++) {
                    Cell sc = r1.createCell(colStart + i);
                    sc.setCellValue(staffCols[i]);
                    sc.setCellStyle(redHeader);
                }

                colStart += 6;
            }

            // ===== DATA ROWS =====
            int rowIdx = 2;

            for (RosterEntry re : entries) {

                Row row = sheet.getRow(rowIdx);
                if (row == null) row = sheet.createRow(rowIdx);

                // Fill Date & Day only once per row
                if (row.getCell(0) == null) {
                    Cell d = row.createCell(0);
                    d.setCellValue(re.getDate().toString());
                    d.setCellStyle(body);

                    Cell day = row.createCell(1);
                    day.setCellValue(re.getDay().toString());
                    day.setCellStyle(body);
                }

                Team t = re.getTeam();

                List<String> members = t.getMembers()
                        .stream()
                        .map(Member::getName)
                        .toList();

                String backup = t.getBackup() != null ? t.getBackup().getName() : "";

                // Base column
                int base = switch (re.getShift()) {
                    case MORNING -> 2;
                    case EVENING -> 8;
                    case NIGHT -> 14;
                };

                // Fill members
                for (int i = 0; i < 4; i++) {
                    Cell cell = row.createCell(base + i);
                    cell.setCellValue(i < members.size() ? members.get(i) : "");
                    cell.setCellStyle(body);
                }

                // backup
                Cell backupCell = row.createCell(base + 5);
                backupCell.setCellValue(backup);
                backupCell.setCellStyle(body);

                rowIdx++;
            }

            // Auto-size
            for (int i = 0; i < 20; i++) sheet.autoSizeColumn(i);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Excel export failed", e);
        }
    }
}
