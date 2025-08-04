package com.sn.darkdata.service;

import com.sn.darkdata.model.NlpEntity;
import com.sn.darkdata.dto.NlpResult;
import com.sn.darkdata.model.OCRResult;
import com.sn.darkdata.repository.NlpEntityRepository;
import com.sn.darkdata.repository.OCRResultRepository;
import lombok.RequiredArgsConstructor;
import opennlp.tools.namefind.*;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.util.Span;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
public class NlpService {

    private final NlpEntityRepository nlpEntityRepository;
    private final OCRResultRepository ocrResultRepository;

    public NlpService(NlpEntityRepository nlpEntityRepository, OCRResultRepository ocrResultRepository) {
        this.nlpEntityRepository = nlpEntityRepository;
        this.ocrResultRepository = ocrResultRepository;
    }

    public NlpResult processText(UUID fileId, String rawText) throws Exception {
        // Load models
        SentenceModel sentModel;
        TokenizerModel tokenModel;
        TokenNameFinderModel personModel;
        TokenNameFinderModel dateModel;
        TokenNameFinderModel locationModel;

        try (
                InputStream sentIn = getClass().getResourceAsStream("/models/en-sent.bin");
                InputStream tokenIn = getClass().getResourceAsStream("/models/en-token.bin");
                InputStream personIn = getClass().getResourceAsStream("/models/en-ner-person.bin");
                InputStream dateIn = getClass().getResourceAsStream("/models/en-ner-date.bin");
                InputStream locIn = getClass().getResourceAsStream("/models/en-ner-location.bin");
        ) {
            sentModel = new SentenceModel(sentIn);
            tokenModel = new TokenizerModel(tokenIn);
            personModel = new TokenNameFinderModel(personIn);
            dateModel = new TokenNameFinderModel(dateIn);
            locationModel = new TokenNameFinderModel(locIn);
        }

        // NLP tools
        SentenceDetectorME sentenceDetector = new SentenceDetectorME(sentModel);
        TokenizerME tokenizer = new TokenizerME(tokenModel);
        NameFinderME personFinder = new NameFinderME(personModel);
        NameFinderME dateFinder = new NameFinderME(dateModel);
        NameFinderME locationFinder = new NameFinderME(locationModel);

        List<NlpResult.SentenceData> sentenceDataList = new ArrayList<>();
        List<NlpEntity> dbEntities = new ArrayList<>();
        int sentenceIndex = 0;
        for (String sentence : sentenceDetector.sentDetect(rawText)) {
            String[] tokens = tokenizer.tokenize(sentence);
            Span[] personSpans = personFinder.find(tokens);
            Span[] dateSpans = dateFinder.find(tokens);
            Span[] locationSpans = locationFinder.find(tokens);

            List<NlpResult.TokenEntity> entities = new ArrayList<>();
            for (int i = 0; i < tokens.length; i++) {
                String type = null;

                if (inSpan(i, personSpans)) type = "PERSON";
                else if (inSpan(i, dateSpans)) type = "DATE";
                else if (inSpan(i, locationSpans)) type = "LOCATION";

                entities.add(new NlpResult.TokenEntity(tokens[i], type));

                // save to DB entity
                NlpEntity db = new NlpEntity();
                db.setFileId(fileId);
                db.setSentence(sentence);
                db.setToken(tokens[i]);
                db.setEntityType(type);
                db.setSentenceIndex(sentenceIndex);
                dbEntities.add(db);
            }

            sentenceDataList.add(new NlpResult.SentenceData(sentence, entities));
            sentenceIndex++;
        }

        // Store in database
        nlpEntityRepository.saveAll(dbEntities);

        return new NlpResult(fileId, sentenceDataList);
    }

    private boolean inSpan(int index, Span[] spans) {
        for (Span span : spans) {
            if (index >= span.getStart() && index < span.getEnd()) {
                return true;
            }
        }
        return false;
    }

    public NlpResult processFromOcr(UUID fileId) throws Exception {
        List<OCRResult> ocrResults = ocrResultRepository.findByFileIdOrderBySourceTypeAscYAscXAsc(fileId);

        if (ocrResults.isEmpty()) {
            throw new IllegalArgumentException("No OCR results found for fileId: " + fileId);
        }

        StringBuilder fullText = new StringBuilder();
        for (OCRResult result : ocrResults) {
            fullText.append(result.getText()).append(" ");
        }

        return processText(fileId, fullText.toString().trim());
    }

}
