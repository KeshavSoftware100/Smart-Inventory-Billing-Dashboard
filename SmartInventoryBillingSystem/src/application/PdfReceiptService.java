package application;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PdfReceiptService {

    private static final String TARGET_DIR = "E:/GeneratedInvoices/";

    /**
     * Compiles data objects and builds an enterprise-grade corporate PDF invoice.
     */
    public static void generateReceiptAsync(String productName, int qty, double unitPrice, double totalBill) {
        Thread pdfThread = new Thread(() -> {
            try {
                // Ensure target output directory exists safely
                File directory = new File(TARGET_DIR);
                if (!directory.exists()) {
                    directory.mkdirs();
                }

                // Generate completely unique tracking identifiers
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
                String readableDate = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss").format(new Date());
                String filePath = TARGET_DIR + "Receipt_" + timestamp + ".pdf";

                // Initialize document geometry boundaries
                Document document = new Document(PageSize.A4, 36, 36, 54, 36);
                PdfWriter.getInstance(document, new FileOutputStream(filePath));
                document.open();

                // Define clean typographic layout scales
                Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, new java.awt.Color(39, 174, 96));
                Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new java.awt.Color(127, 140, 141));
                Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new java.awt.Color(44, 62, 80));
                Font bodyBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new java.awt.Color(44, 62, 80));
                Font bodyNormal = FontFactory.getFont(FontFactory.HELVETICA, 10, new java.awt.Color(44, 62, 80));
             // Replace line 45 with this:
                Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, new java.awt.Color(149, 165, 166));
                // 1. Corporate Identity Header Section
                Paragraph companyName = new Paragraph("ENTERPRISE RETAIL ENGINE", titleFont);
                document.add(companyName);
                Paragraph companySub = new Paragraph("AUTOMATED INVENTORY TERMINAL LEDGER", subTitleFont);
                companySub.setSpacingAfter(25);
                document.add(companySub);

                // 2. Metadata Context Block
             // Change this line:
                Paragraph metaHeader = new Paragraph("TRANSACTION RECEIPT", headingFont);
                metaHeader.setSpacingAfter(10);
                document.add(metaHeader);

                Paragraph metaDetails = new Paragraph();
                metaDetails.setFont(bodyNormal);
                metaDetails.add(new Chunk("Receipt Date: ", bodyBold));
                metaDetails.add(readableDate + "\n");
                metaDetails.add(new Chunk("Terminal Register: ", bodyBold));
                metaDetails.add("Localhost DB Terminal Secure Loop\n");
                metaDetails.add(new Chunk("Transaction Status: ", bodyBold));
                metaDetails.add("PAID / VERIFIED\n\n");
                metaDetails.setSpacingAfter(20);
                document.add(metaDetails);

                // 3. Tabular Item Breakdown Section
                PdfPTable table = new PdfPTable(4); // 4 columns
                table.setWidthPercentage(100);
                table.setWidths(new float[]{50f, 15f, 15f, 20f}); // Column proportional widths

                // Table Header cells styling
                java.awt.Color headerBg = new java.awt.Color(44, 62, 80);
                Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, java.awt.Color.WHITE);

                String[] headers = {"Product Description", "Unit Price", "Quantity", "Total Cost"};
                for (String header : headers) {
                    PdfPCell cell = new PdfPCell(new Paragraph(header, tableHeaderFont));
                    cell.setBackgroundColor(headerBg);
                    cell.setPadding(8);
                    cell.setBorderColor(new java.awt.Color(226, 232, 240));
                    table.addCell(cell);
                }

                // Populating transactional breakdown rows
                table.addCell(new PdfPCell(new Paragraph(productName, bodyNormal)));
                table.addCell(new PdfPCell(new Paragraph("$" + String.format("%.2f", unitPrice), bodyNormal)));
                table.addCell(new PdfPCell(new Paragraph(String.valueOf(qty), bodyNormal)));
                table.addCell(new PdfPCell(new Paragraph("$" + String.format("%.2f", totalBill), bodyBold)));

                // Normalize cells layout padding uniform structure
                for (int i = 0; i < 4; i++) {
                    table.getRows().get(1).getCells()[i].setPadding(10);
                    table.getRows().get(1).getCells()[i].setBorderColor(new java.awt.Color(226, 232, 240));
                }
                table.setSpacingAfter(25);
                document.add(table);

                // 4. Grand Financial Totals Statement
                Paragraph totalStatement = new Paragraph();
                totalStatement.setAlignment(Element.ALIGN_RIGHT);
                totalStatement.setFont(bodyNormal);
                totalStatement.add(new Chunk("SUBTOTAL: $" + String.format("%.2f", totalBill) + "\n", bodyNormal));
                totalStatement.add(new Chunk("TOTAL AMOUNT PAID DUE: $" + String.format("%.2f", totalBill), headingFont));
                totalStatement.setSpacingAfter(40);
                document.add(totalStatement);

                // 5. Legal Footer Notice Compliance
                Paragraph footer = new Paragraph("Thank you for your transaction! A digital copy of this ledger entry has been permanently synchronized with your local SQL instance server secure node safely.", footerFont);
                footer.setAlignment(Element.ALIGN_CENTER);
                document.add(footer);

                document.close();
                System.out.println("[PDF Service] High-fidelity invoice successfully compiled down to file layout: " + filePath);

            } catch (Exception e) {
                System.err.println("[PDF Service] Critical structural failure occurred compiling document context.");
                e.printStackTrace();
            }
        });

        pdfThread.setDaemon(true);
        pdfThread.start();
    }
}