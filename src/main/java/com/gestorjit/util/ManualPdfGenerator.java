package com.gestorjit.util;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import java.io.BufferedReader;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ManualPdfGenerator {
    public static void main(String[] args) {
        Path input = Paths.get("src", "main", "resources", "ManualUsuario.md");
        Path outDir = Paths.get("build", "reports");
        Path output = outDir.resolve("ManualUsuario.pdf");
        try {
            Files.createDirectories(outDir);
            try (BufferedReader reader = Files.newBufferedReader(input);
                 OutputStream fos = Files.newOutputStream(output)) {
                Document document = new Document();
                PdfWriter.getInstance(document, fos);
                document.open();
                String line;
                while ((line = reader.readLine()) != null) {
                    document.add(new Paragraph(line));
                }
                document.close();
            }
            System.out.println("PDF gerado: " + output.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("Erro ao gerar PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
