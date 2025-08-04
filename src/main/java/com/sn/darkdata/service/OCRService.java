package com.sn.darkdata.service;

import com.sn.darkdata.model.OCRResult;
import com.sn.darkdata.repository.OCRResultRepository;
import lombok.RequiredArgsConstructor;
import net.sourceforge.tess4j.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OCRService {

    private final OCRResultRepository ocrResultRepository;

    public OCRService(OCRResultRepository ocrResultRepository) {
        this.ocrResultRepository = ocrResultRepository;
    }

    public List<OCRResult> processImage(UUID fileId, File imageFile) {
        ITesseract tesseract = new Tesseract();
        tesseract.setDatapath("C:\\Program Files\\Tesseract-OCR\\tessdata"); // or wherever tessdata is installed

        try {
            List<Word> words = tesseract.getWords(ImageIO.read(imageFile), ITessAPI.TessPageIteratorLevel.RIL_WORD);

            List<OCRResult> results = words.stream().map(word -> {
                OCRResult result = new OCRResult();
                result.setFileId(fileId);
                result.setText(word.getText());
                result.setX(word.getBoundingBox().x);
                result.setY(word.getBoundingBox().y);
                result.setWidth(word.getBoundingBox().width);
                result.setHeight(word.getBoundingBox().height);
                result.setSourceType("image");
                return result;
            }).collect(Collectors.toList());

            return ocrResultRepository.saveAll(results);
        } catch (Exception e) {
            throw new RuntimeException("OCR failed: " + e.getMessage());
        }
    }

    public List<OCRResult> processPdf(UUID fileId, File pdfFile) {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            ITesseract tesseract = new Tesseract();
            tesseract.setDatapath("C:\\Program Files\\Tesseract-OCR\\tessdata");

            List<OCRResult> allResults = new ArrayList<>();

            for (int page = 0; page < document.getNumberOfPages(); ++page) {
                BufferedImage image = pdfRenderer.renderImageWithDPI(page, 300);
                File tempImage = File.createTempFile("page_" + page + "_", ".png");
                ImageIO.write(image, "png", tempImage);

                List<Word> words = tesseract.getWords(ImageIO.read(tempImage), ITessAPI.TessPageIteratorLevel.RIL_WORD);

                int finalPage = page;
                List<OCRResult> results = words.stream().map(word -> {
                    OCRResult result = new OCRResult();
                    result.setFileId(fileId);
                    result.setText(word.getText());
                    result.setX(word.getBoundingBox().x);
                    result.setY(word.getBoundingBox().y);
                    result.setWidth(word.getBoundingBox().width);
                    result.setHeight(word.getBoundingBox().height);
                    result.setSourceType("pdf:page-" + finalPage);
                    return result;
                }).toList();

                allResults.addAll(results);
                tempImage.delete(); // cleanup
            }

            return ocrResultRepository.saveAll(allResults);
        } catch (Exception e) {
            throw new RuntimeException("PDF OCR failed: " + e.getMessage(), e);
        }
    }
}
