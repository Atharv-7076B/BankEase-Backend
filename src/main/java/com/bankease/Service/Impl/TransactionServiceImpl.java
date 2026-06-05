package com.bankease.Service.Impl;

import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bankease.Domain.TransactionType;
import com.bankease.Model.Transaction;
import com.bankease.Repository.CustomerRepository;
import com.bankease.Repository.TransactionRepository;
import com.bankease.ResponseDTO.TransactionResponseDTO;
import com.bankease.Service.TransactionService;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;

    @Override
    public Page<TransactionResponseDTO> getTransactions(
            Long accountNumber,
            LocalDate startDate,
            LocalDate endDate,
            TransactionType transactionType,
            Pageable pageable
    ) {
        Specification<Transaction> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("accountNumber"), accountNumber));

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("timestamp"), startDate.atStartOfDay()));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("timestamp"), endDate.atTime(LocalTime.MAX)));
            }
            if (transactionType != null) {
                predicates.add(cb.equal(root.get("type"), transactionType));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return transactionRepository.findAll(spec, pageable).map(TransactionResponseDTO::from);
    }

    @Override
    public byte[] generateMonthlyStatementPdf(Long accountNumber, int month, int year) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);

        List<Transaction> transactions = transactionRepository
                .findByAccountNumberAndTimestampBetweenOrderByTimestampDesc(accountNumber, start, end);

        double totalDeposits = transactions.stream()
                .filter(txn -> txn.getType() == TransactionType.DEPOSIT)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalWithdrawals = transactions.stream()
                .filter(txn -> txn.getType() == TransactionType.WITHDRAW)
                .mapToDouble(Transaction::getAmount)
                .sum();

        String customerName = customerRepository.findByAccountNumber(accountNumber)
                .map(customer -> customer.getName())
                .orElse("N/A");

        return buildStatementPdf(accountNumber, customerName, yearMonth, transactions, totalDeposits, totalWithdrawals);
    }

    private byte[] buildStatementPdf(
            Long accountNumber,
            String customerName,
            YearMonth yearMonth,
            List<Transaction> transactions,
            double totalDeposits,
            double totalWithdrawals
    ) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font sectionTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

            Paragraph title = new Paragraph("BANKEASE BANK", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("Monthly Statement", subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(6f);
            document.add(subtitle);

            document.add(new Chunk(new LineSeparator()));
            addSpacing(document, 12f);

            PdfPTable accountInfoTable = new PdfPTable(2);
            accountInfoTable.setWidthPercentage(100);
            accountInfoTable.setWidths(new float[]{1f, 1f});

            String period = yearMonth.getMonth().name().substring(0, 1)
                    + yearMonth.getMonth().name().substring(1).toLowerCase(Locale.ROOT)
                    + " " + yearMonth.getYear();
            String generatedOn = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            addInfoCell(accountInfoTable, "Account Number", String.valueOf(accountNumber), bodyFont, sectionTitleFont);
            addInfoCell(accountInfoTable, "Period", period, bodyFont, sectionTitleFont);
            addInfoCell(accountInfoTable, "Customer Name", customerName, bodyFont, sectionTitleFont);
            addInfoCell(accountInfoTable, "Generated On", generatedOn, bodyFont, sectionTitleFont);

            document.add(accountInfoTable);
            addSpacing(document, 12f);

            Paragraph tableTitle = new Paragraph("Transactions", sectionTitleFont);
            tableTitle.setSpacingAfter(6f);
            document.add(tableTitle);

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3.4f, 1.8f, 1.8f, 3.2f});
            table.setHeaderRows(1);
            table.setSpacingAfter(10f);

            addHeaderCell(table, "Timestamp", headerFont);
            addHeaderCell(table, "Type", headerFont);
            addHeaderCell(table, "Amount", headerFont);
            addHeaderCell(table, "Transaction ID", headerFont);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (Transaction txn : transactions) {
                addBodyCell(table, txn.getTimestamp().format(formatter), bodyFont, Element.ALIGN_LEFT);
                addBodyCell(table, txn.getType().name(), bodyFont, Element.ALIGN_CENTER);
                addBodyCell(table, formatInr(txn.getAmount()), bodyFont, Element.ALIGN_RIGHT);
                addBodyCell(table, String.valueOf(txn.getId()), bodyFont, Element.ALIGN_LEFT);
            }

            document.add(table);

            PdfPTable summaryTable = new PdfPTable(1);
            summaryTable.setWidthPercentage(100);
            PdfPCell summaryCell = new PdfPCell();
            summaryCell.setBackgroundColor(new java.awt.Color(245, 247, 250));
            summaryCell.setPadding(12f);
            summaryCell.setBorder(Rectangle.BOX);

            summaryCell.addElement(new Paragraph("Total Deposits: " + formatInr(totalDeposits), sectionTitleFont));
            summaryCell.addElement(new Paragraph("Total Withdrawals: " + formatInr(totalWithdrawals), sectionTitleFont));
            summaryCell.addElement(new Paragraph("Net Movement: " + formatInr(totalDeposits - totalWithdrawals), sectionTitleFont));
            summaryTable.addCell(summaryCell);
            document.add(summaryTable);

            addSpacing(document, 14f);
            document.add(new Chunk(new LineSeparator()));
            addSpacing(document, 8f);

            Paragraph footer1 = new Paragraph("This is a system generated statement. No signature required.", footerFont);
            footer1.setAlignment(Element.ALIGN_CENTER);
            document.add(footer1);

            Paragraph footer2 = new Paragraph("BankEase Bank © 2026", footerFont);
            footer2.setAlignment(Element.ALIGN_CENTER);
            document.add(footer2);

            document.close();
            return outputStream.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("Unable to generate statement PDF", ex);
        } catch (Exception ex) {
            throw new IllegalStateException("Unexpected PDF generation error", ex);
        }
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell headerCell = new PdfPCell(new Phrase(text, font));
        headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        headerCell.setBackgroundColor(new java.awt.Color(235, 238, 242));
        headerCell.setPadding(8f);
        headerCell.setBorder(Rectangle.BOX);
        table.addCell(headerCell);
    }

    private void addBodyCell(PdfPTable table, String text, Font font, int alignment) {
        PdfPCell bodyCell = new PdfPCell(new Phrase(text, font));
        bodyCell.setHorizontalAlignment(alignment);
        bodyCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        bodyCell.setPadding(7f);
        bodyCell.setBorder(Rectangle.BOX);
        table.addCell(bodyCell);
    }

    private void addInfoCell(PdfPTable table, String label, String value, Font valueFont, Font labelFont) {
        PdfPCell infoCell = new PdfPCell();
        infoCell.setBorder(Rectangle.NO_BORDER);
        infoCell.setPaddingBottom(6f);
        infoCell.addElement(new Paragraph(label + ":", labelFont));
        infoCell.addElement(new Paragraph(value, valueFont));
        table.addCell(infoCell);
    }

    private void addSpacing(Document document, float spacingBefore) {
        Paragraph spacer = new Paragraph(" ");
        spacer.setSpacingBefore(spacingBefore);
        document.add(spacer);
    }

    private String formatInr(double amount) {
        NumberFormat numberFormat = NumberFormat.getNumberInstance(new Locale("en", "IN"));
        numberFormat.setMinimumFractionDigits(2);
        numberFormat.setMaximumFractionDigits(2);
        return "₹" + numberFormat.format(amount);
    }
}

