package controller;

import dal.TransactionDAO;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/incomeManagementAdm")
public class IncomeManagementAdmServlet extends HttpServlet {

    private TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String filterType = request.getParameter("filterType");
        int year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR); // Mặc định năm hiện tại (2025)
        int selectedMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1; // Mặc định tháng hiện tại
        int selectedWeek = java.util.Calendar.getInstance().get(java.util.Calendar.WEEK_OF_YEAR); // Mặc định tuần hiện tại

        if (request.getParameter("year") != null) {
            year = Integer.parseInt(request.getParameter("year"));
        }
        if (request.getParameter("month") != null) {
            selectedMonth = Integer.parseInt(request.getParameter("month"));
        }
        if (request.getParameter("week") != null) {
            selectedWeek = Integer.parseInt(request.getParameter("week"));
        }

        List<Double> data = null;
        List<String> labels = null;
        double totalIncome = 0.0;

        try {
            totalIncome = transactionDAO.getTotalIncome();
            System.out.println("Total Income: " + totalIncome); // Debug
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Error fetching total income: " + e.getMessage()); // Thêm debug lỗi
            totalIncome = 0.0; // Giá trị mặc định nếu lỗi
        }

        if ("month".equals(filterType)) {
            try {
                data = transactionDAO.getWeeklyIncomeInMonthAdm(year, selectedMonth);
                labels = generateWeekLabels(year, selectedMonth);
                System.out.println("Filter: Month, Year: " + year + ", Month: " + selectedMonth + ", Data: " + data + ", Labels: " + labels);
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("Error fetching monthly data: " + e.getMessage()); // Thêm debug lỗi
                data = new ArrayList<>();
                labels = new ArrayList<>();
            }
        } else if ("week".equals(filterType)) {
            try {
                data = transactionDAO.getDailyIncomeInWeekAdm(year, selectedWeek);
                labels = generateDayLabels(year, selectedWeek);
                System.out.println("Filter: Week, Year: " + year + ", Week: " + selectedWeek + ", Data: " + data + ", Labels: " + labels);
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("Error fetching weekly data: " + e.getMessage()); // Thêm debug lỗi
                data = new ArrayList<>();
                labels = new ArrayList<>();
            }
        } else { // Mặc định hoặc chọn "year"
            try {
                data = transactionDAO.getMonthlyIncomeInYearAdm(year);
                labels = generateMonthLabels();
                System.out.println("Filter: Year, Year: " + year + ", Data: " + data + ", Labels: " + labels);
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("Error fetching yearly data: " + e.getMessage()); // Thêm debug lỗi
                data = new ArrayList<>();
                labels = new ArrayList<>();
            }
        }

        request.setAttribute("data", data);
        request.setAttribute("labels", labels);
        request.setAttribute("year", year);
        request.setAttribute("filterType", filterType);
        request.setAttribute("totalIncome", totalIncome);
        request.setAttribute("currentYear", year); // Để khớp với input year
        request.getRequestDispatcher("incomeManagementAdm.jsp").forward(request, response);
    }

    private List<String> generateMonthLabels() {
        List<String> labels = new ArrayList<>();
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        for (String month : months) {
            labels.add(month);
        }
        return labels;
    }

    private List<String> generateWeekLabels(int year, int month) {
        List<String> labels = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, 1);
        int firstWeek = new TransactionDAO().getWeekOfYear(cal.getTime());
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        int lastWeek = new TransactionDAO().getWeekOfYear(cal.getTime());
        for (int i = firstWeek; i <= lastWeek; i++) {
            labels.add("Week " + i);
        }
        return labels;
    }

    private List<String> generateDayLabels(int year, int week) {
        List<String> labels = new ArrayList<>();
        Calendar cal = new TransactionDAO().getStartOfWeek(year, week);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM");
        for (int i = 0; i < 7; i++) {
            Calendar dayCal = (Calendar) cal.clone();
            dayCal.add(Calendar.DAY_OF_MONTH, i);
            labels.add(sdf.format(dayCal.getTime()));
        }
        return labels;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}