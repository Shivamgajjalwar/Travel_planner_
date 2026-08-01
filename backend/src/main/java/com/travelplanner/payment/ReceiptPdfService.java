package com.travelplanner.payment;

import com.travelplanner.payment.dto.ReceiptResponse;
import com.travelplanner.exception.ResourceNotFoundException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class ReceiptPdfService {
    private final Path receiptDirectory;

    public ReceiptPdfService(@Value("${receipt.storage.path}") String receiptStoragePath) {
        this.receiptDirectory = Path.of(receiptStoragePath).toAbsolutePath().normalize();
    }

    public String generate(ReceiptResponse receipt) {
        try {
            Files.createDirectories(receiptDirectory);
            Path receiptPath = receiptDirectory.resolve(receipt.receiptNumber() + ".pdf").normalize();
            if (!receiptPath.startsWith(receiptDirectory)) throw new IllegalStateException("Invalid receipt storage path.");
            try (PDDocument document = new PDDocument()) {
                PDPage page = new PDPage();
                document.addPage(page);
                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    writeReceipt(content, receipt);
                }
                document.save(receiptPath.toFile());
            }
            return receiptPath.toString();
        } catch (IOException ex) {
            throw new ReceiptGenerationException("Unable to generate payment receipt.", ex);
        }
    }

    public byte[] read(String receiptFilePath) {
        try {
            if (receiptFilePath == null || receiptFilePath.isBlank()) throw new ResourceNotFoundException("Receipt not found.");
            Path path = Path.of(receiptFilePath).toAbsolutePath().normalize();
            if (!path.startsWith(receiptDirectory) || !Files.isRegularFile(path)) throw new ResourceNotFoundException("Receipt not found.");
            return Files.readAllBytes(path);
        } catch (IOException ex) {
            throw new ReceiptGenerationException("Unable to read payment receipt.", ex);
        }
    }

    public void deleteOnTransactionRollback(String receiptFilePath) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    try { Files.deleteIfExists(Path.of(receiptFilePath)); }
                    catch (IOException ignored) { }
                }
            }
        });
    }

    private void writeReceipt(PDPageContentStream content, ReceiptResponse receipt) throws IOException {
        PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        float y = 760;
        y = line(content, bold, 20, 50, y, "TRAVEL PLANNER");
        y = line(content, regular, 11, 50, y - 8, "Payment Receipt");
        y -= 16;
        y = field(content, bold, regular, y, "Receipt Number", receipt.receiptNumber());
        y = field(content, bold, regular, y, "Payment ID", receipt.paymentId());
        y = field(content, bold, regular, y, "Trip ID", String.valueOf(receipt.tripId()));
        y = field(content, bold, regular, y, "Date", String.valueOf(receipt.paymentDate()));
        y = field(content, bold, regular, y, "Customer", receipt.userName());
        y = field(content, bold, regular, y, "Email", receipt.email());
        y = field(content, bold, regular, y, "Transport Details", receipt.transportSummary());
        y = field(content, bold, regular, y, "Hotel Details", receipt.hotelSummary());
        y = field(content, bold, regular, y, "Bookings", receipt.bookingSummary());
        y = field(content, bold, regular, y, "Total Paid", receipt.currency() + " " + receipt.amount());
        y = field(content, bold, regular, y, "Payment Method", receipt.paymentMethod());
        field(content, bold, regular, y, "Payment Status", "SUCCESS");
        line(content, regular, 10, 50, 70, "Thank you for choosing Travel Planner.");
    }

    private float field(PDPageContentStream content, PDType1Font bold, PDType1Font regular, float y, String label, String value) throws IOException {
        line(content, bold, 10, 50, y, label + ":");
        return line(content, regular, 10, 180, y, value == null ? "Not applicable" : value) - 22;
    }

    private float line(PDPageContentStream content, PDType1Font font, int size, float x, float y, String text) throws IOException {
        content.beginText(); content.setFont(font, size); content.newLineAtOffset(x, y); content.showText(text == null ? "" : text); content.endText();
        return y;
    }
}
