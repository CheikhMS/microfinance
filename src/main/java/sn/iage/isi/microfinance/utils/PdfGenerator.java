package sn.iage.isi.microfinance.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import sn.iage.isi.microfinance.model.Account;
import sn.iage.isi.microfinance.model.Operation;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Génère le relevé de compte au format PDF (§20) : infos client/compte,
 * période, tableau des opérations, totaux dépôts/retraits, solde final.
 */
public class PdfGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static byte[] generateAccountStatement(
            Account account,
            List<Operation> operations,
            LocalDate dateDebut,
            LocalDate dateFin
    ) throws DocumentException {

        Document document = new Document(PageSize.A4, 40, 40, 50, 50);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font subtitleFont = new Font(Font.HELVETICA, 12, Font.BOLD);
        Font normalFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
        Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD);

        Paragraph title = new Paragraph("MICROBANK", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph("RELEVÉ DE COMPTE", subtitleFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(20);
        document.add(subtitle);

        document.add(new Paragraph(
                "Client : " + account.getClient().getNom() + " " + account.getClient().getPrenom(),
                normalFont
        ));
        document.add(new Paragraph("Compte : " + account.getNumeroCompte(), normalFont));
        document.add(new Paragraph("Type : " + account.getType(), normalFont));

        String periode = (dateDebut != null ? dateDebut.format(DATE_FORMAT) : "Début")
                + " - "
                + (dateFin != null ? dateFin.format(DATE_FORMAT) : "Aujourd'hui");

        document.add(new Paragraph("Période : " + periode, normalFont));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2, 2, 3, 3});

        addHeaderCell(table, "Date", headerFont);
        addHeaderCell(table, "Référence", headerFont);
        addHeaderCell(table, "Type", headerFont);
        addHeaderCell(table, "Montant", headerFont);

        BigDecimal totalDepots = BigDecimal.ZERO;
        BigDecimal totalRetraits = BigDecimal.ZERO;

        for (Operation op : operations) {

            table.addCell(new PdfPCell(new Phrase(op.getDateOperation().format(DATE_FORMAT), normalFont)));
            table.addCell(new PdfPCell(new Phrase(op.getReference(), normalFont)));
            table.addCell(new PdfPCell(new Phrase(op.getType(), normalFont)));
            table.addCell(new PdfPCell(new Phrase(op.getMontant().toString(), normalFont)));

            if ("DEPOT".equals(op.getType()) || "VIREMENT_RECU".equals(op.getType())) {
                totalDepots = totalDepots.add(op.getMontant());
            } else {
                totalRetraits = totalRetraits.add(op.getMontant());
            }
        }

        document.add(table);
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Total des dépôts : " + totalDepots + " FCFA", normalFont));
        document.add(new Paragraph("Total des retraits : " + totalRetraits + " FCFA", normalFont));

        Paragraph soldeFinal = new Paragraph("Solde final : " + account.getSolde() + " FCFA", subtitleFont);
        soldeFinal.setSpacingBefore(10);
        document.add(soldeFinal);

        document.close();

        return out.toByteArray();
    }

    private static void addHeaderCell(PdfPTable table, String text, Font font) {

        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(230, 230, 230));
        cell.setPadding(5);

        table.addCell(cell);
    }
}