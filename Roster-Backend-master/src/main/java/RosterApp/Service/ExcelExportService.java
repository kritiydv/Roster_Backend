package RosterApp.Service;

public interface ExcelExportService {
    byte[] exportMonthly(Integer year, Integer month);
}