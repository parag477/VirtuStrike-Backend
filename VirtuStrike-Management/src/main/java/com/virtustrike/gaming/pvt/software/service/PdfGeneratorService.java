package com.virtustrike.gaming.pvt.software.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.virtustrike.gaming.pvt.software.entity.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
public class PdfGeneratorService {

	public byte[] generateInvoiceFromBooking(BookingDetail booking) {
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			PdfWriter writer = new PdfWriter(baos);
			PdfDocument pdf = new PdfDocument(writer);
			Document doc = new Document(pdf);

			// Extract Entities
			User user = booking.getUser();
			Game game = booking.getGame();
			Payment payment = booking.getPayment();
			List<BookingSlot> bookingSlots = booking.getSlots();

			//  Price & GST Calculation
			int totalPlayers = booking.getPlayer();
			BigDecimal totalPrice = BigDecimal.valueOf(booking.getTotalPrice()); 

			BigDecimal gstMultiplier = new BigDecimal("1.18"); 
			BigDecimal gstRate = new BigDecimal("0.09");

			BigDecimal basePrice = totalPrice.divide(gstMultiplier, 2, RoundingMode.HALF_UP);
			BigDecimal cgst = basePrice.multiply(gstRate).setScale(2, RoundingMode.HALF_UP);
			BigDecimal sgst = basePrice.multiply(gstRate).setScale(2, RoundingMode.HALF_UP);
			BigDecimal ratePerPlayer = basePrice.divide(BigDecimal.valueOf(totalPlayers), 2, RoundingMode.HALF_UP);

			// Header
			doc.add(new Paragraph("TAX INVOICE").setBold().setFontSize(16).setTextAlignment(TextAlignment.CENTER));
			doc.add(new Paragraph("VirtuStrike Gaming Zone").setFontSize(14).setBold());
			doc.add(new Paragraph("Scheme 78 ,Vijay Nager , Indore, MP - 452010"));
			doc.add(new Paragraph("GSTIN: 23DCHPM3911E1ZZ | Email: vishal@virtustrike.com | PAN: AAHPL1234A"));
			doc.add(new Paragraph(" "));

			// Bill To
			doc.add(new Paragraph("Bill To:").setBold());
			doc.add(new Paragraph(user.getFullName()));
			doc.add(new Paragraph(user.getEmail()));
			doc.add(new Paragraph(user.getMobileNumber()));
			doc.add(new Paragraph(" "));

			// Game Info Table
			Table table = new Table(UnitValue.createPercentArray(new float[] { 4, 2, 2, 2 })).useAllAvailableWidth();
			table.addHeaderCell("Description").setBold();
			table.addHeaderCell("Players").setBold();
			table.addHeaderCell("Price").setBold();
			table.addHeaderCell("Amount").setBold();

			table.addCell("Game: " + game.getName());
			table.addCell(String.valueOf(totalPlayers));
			table.addCell("₹" + ratePerPlayer);
			table.addCell("₹" + basePrice);
			doc.add(table);
			doc.add(new Paragraph(" "));

			// Tax Summary
			Table taxTable = new Table(UnitValue.createPercentArray(new float[] { 3, 1 })).useAllAvailableWidth();
			taxTable.addCell("Add: CGST @9%").addCell("₹" + cgst);
			taxTable.addCell("Add: SGST @9%").addCell("₹" + sgst);
			taxTable.addCell("Total (Before Tax)").addCell("₹" + basePrice);
			taxTable.addCell(new Cell().add(new Paragraph("Grand Total").setBold()))
					.addCell(new Cell().add(new Paragraph("₹" + totalPrice).setBold()));
			doc.add(taxTable);
			doc.add(new Paragraph(" "));

			// Slot Info
			doc.add(new Paragraph("Slot Date(s) & Time(s):").setBold());
			if (bookingSlots != null && !bookingSlots.isEmpty()) {
				bookingSlots
						.sort(Comparator.comparing(BookingSlot::getSlotDate).thenComparing(bs -> bs.getSlot().getId()));

				DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

				for (BookingSlot bs : bookingSlots) {
					LocalDate localDate;

					// Handle java.sql.Date safely
					if (bs.getSlotDate() instanceof java.sql.Date) {
						localDate = ((java.sql.Date) bs.getSlotDate()).toLocalDate();
					} else {
						localDate = bs.getSlotDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
					}

					String date = localDate.format(dateFormatter);
					String time = bs.getSlot().getSlotTime();
					doc.add(new Paragraph("• " + date + " - " + time));
				}
			} else {
				doc.add(new Paragraph("No slots assigned."));
			}
			doc.add(new Paragraph(" "));

			// (Optional) Payment Info
			// doc.add(new Paragraph("Payment Mode: " + payment.getPaymentMethod()));
			// doc.add(new Paragraph("Transaction ID: " + payment.getTransactionId()));
			// doc.add(new Paragraph("Booking Date: " + booking.getBookingDate()));
			// doc.add(new Paragraph(" "));

			// Important Notes 
			doc.add(new Paragraph("Note:").setBold());
			doc.add(new Paragraph("• Please arrive at least 5 minutes before your slot time."));
			doc.add(new Paragraph("• No refund will be issued after the slot time expires."));
			doc.add(new Paragraph(" "));

			// Footer
			doc.add(new Paragraph("Thank you for gaming with us!").setTextAlignment(TextAlignment.CENTER).setItalic());
			doc.add(new Paragraph("This is a computer-generated invoice. No signature required.").setFontSize(9)
					.setTextAlignment(TextAlignment.CENTER));

			doc.close();
			return baos.toByteArray();

		} catch (Exception e) {
			throw new RuntimeException("Failed to generate invoice", e);
		}
	}
}