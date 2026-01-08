package financeapp;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ExportPdf {

    public static void snimiTekstUPdf(String tekst, File fajl) throws Exception {
        List<String> linije = prelomiTekst(tekst, 110);

        try (PDDocument doc = new PDDocument()) {
            PDRectangle size = PDRectangle.A4;

            float margin = 40f;
            float fontSize = 10f;
            float leading = 12f;

            float yStart = size.getHeight() - margin;
            float y = yStart;

            PDType0Font font = PDType0Font.load(doc, new File("C:/Windows/Fonts/arial.ttf"));

            PDPage page = new PDPage(size);
            doc.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(doc, page);
            cs.setFont(font, fontSize);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.setLeading(leading);

            for (String line : linije) {
                if (y - leading < margin) {
                    cs.endText();
                    cs.close();

                    page = new PDPage(size);
                    doc.addPage(page);

                    cs = new PDPageContentStream(doc, page);
                    cs.setFont(font, fontSize);
                    cs.beginText();
                    y = yStart;
                    cs.newLineAtOffset(margin, y);
                    cs.setLeading(leading);
                }

                String safe = (line == null) ? "" : line;
                cs.showText(safe);
                cs.newLine();
                y -= leading;
            }

            cs.endText();
            cs.close();

            doc.save(fajl);
        }
    }

    private static List<String> prelomiTekst(String tekst, int maxDuzina) {
        List<String> out = new ArrayList<>();
        if (tekst == null) return out;

        String[] lines = tekst.replace("\r\n", "\n").split("\n");
        for (String line : lines) {
            if (line.length() <= maxDuzina) {
                out.add(line);
            } else {
                int i = 0;
                while (i < line.length()) {
                    int end = Math.min(i + maxDuzina, line.length());
                    out.add(line.substring(i, end));
                    i = end;
                }
            }
        }
        return out;
    }
}
