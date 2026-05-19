<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="dal.QuestionReportDAO" %>
<%@ page import="model.QuestionReport" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <title>Question Report Statistics - Cyborg</title>
    <link href="vendor/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/templatemo-cyborg-gaming.css">
    <style>
        .stats-container {
            display: flex;
            justify-content: space-around;
            margin: 20px 0;
        }
        .stats-box {
            background-color: #e0e7ff;
            padding: 20px;
            border-radius: 10px;
            text-align: center;
            width: 200px;
        }
        .stats-box h3 {
            margin: 0;
            color: #ec6090;
            font-size: 24px;
        }
        .stats-box p {
            margin: 5px 0 0;
            color: #1e293b;
        }
    </style>
</head>
<body>
    <%@include file="navbar.jsp" %>
    <div class="container">
        <div class="row">
            <div class="col-lg-12">
                <div class="page-content">
                    <div class="heading-section">
                        <h4><em>Question Report</em> Statistics</h4>
                    </div>
                    <%
                        QuestionReportDAO dao = new QuestionReportDAO();
                        List<QuestionReport> reports = dao.getAllReports();
                        int pendingCount = 0, reviewedCount = 0, resolvedCount = 0;
                        for (QuestionReport report : reports) {
                            switch (report.getStatus()) {
                                case "Pending": pendingCount++; break;
                                case "Reviewed": reviewedCount++; break;
                                case "Resolved": resolvedCount++; break;
                            }
                        }
                        request.setAttribute("pendingCount", pendingCount);
                        request.setAttribute("reviewedCount", reviewedCount);
                        request.setAttribute("resolvedCount", resolvedCount);
                    %>
                    <div class="stats-container">
                        <div class="stats-box">
                            <h3>${pendingCount}</h3>
                            <p>Pending Reports</p>
                        </div>
                        <div class="stats-box">
                            <h3>${reviewedCount}</h3>
                            <p>Reviewed Reports</p>
                        </div>
                        <div class="stats-box">
                            <h3>${resolvedCount}</h3>
                            <p>Resolved Reports</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <footer>
        <div class="container">
            <p>Copyright © 2023 Cyborg Gaming Company. All rights reserved.</p>
        </div>
    </footer>
    <script src="vendor/jquery/jquery.min.js"></script>
    <script src="vendor/bootstrap/js/bootstrap.min.js"></script>
</body>
</html>