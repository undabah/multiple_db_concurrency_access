package org.example.multipledb.reporting;

import java.time.LocalDateTime;

public class Report {
    private Long id;
    private String title;
    private String reportType;
    private String data;
    private LocalDateTime generatedAt;

    public Report() {}

    public Report(String title, String reportType, String data) {
        this.title = title;
        this.reportType = reportType;
        this.data = data;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
