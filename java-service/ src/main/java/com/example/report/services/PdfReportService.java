package com.example.report.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.Map;

@Service
public class PdfReportService {

    public byte[] generateStudentReport(JsonNode student) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font sectionFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            Font textFont = new Font(Font.HELVETICA, 10);

            doc.add(new Paragraph("Student Report", titleFont));
            doc.add(new Paragraph(
                    "Generated at: " + ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME),
                    textFont
            ));
            doc.add(Chunk.NEWLINE);

            String fullName = pick(student, "full_name", "name");
            if (fullName != null && !fullName.isBlank()) {
                doc.add(new Paragraph(fullName, sectionFont));
                doc.add(Chunk.NEWLINE);
            }

            doc.add(new Paragraph("Details", sectionFont));
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{30f, 70f});

            Iterator<Map.Entry<String, JsonNode>> fields = student.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> f = fields.next();
                String key = f.getKey();
                String value = f.getValue().isTextual() ? f.getValue().asText() : f.getValue().toString();

                table.addCell(new Phrase(key, new Font(Font.HELVETICA, 10, Font.BOLD)));
                table.addCell(new Phrase(value, textFont));
            }

            doc.add(table);
            doc.close();

            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed: " + e.getMessage(), e);
        }
    }

    private String pick(JsonNode node, String... keys) {
        for (String k : keys) {
            if (node.has(k) && node.get(k).isValueNode()) {
                return node.get(k).asText();
            }
        }
        return null;
    }
}
