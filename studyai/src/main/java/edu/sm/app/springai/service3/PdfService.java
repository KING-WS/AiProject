package edu.sm.app.springai.service3;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PdfService {

    private final Path rootLocation = Paths.get("src/main/resources/pdf_uploads");
    private final ChatClient.Builder chatClientBuilder;
    private final EmbeddingModel embeddingModel; // 벡터 변환을 위한 모델

    // 파일별로 생성된 벡터 저장소를 관리하기 위한 맵
    private final Map<String, VectorStore> vectorStoreMap = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(rootLocation);
            log.info("PDF 업로드 디렉토리 생성 완료: {}", rootLocation.toString());
        } catch (IOException e) {
            log.error("PDF 업로드 디렉토리를 생성할 수 없습니다.", e);
            throw new RuntimeException("Could not initialize storage", e);
        }
    }

    public String store(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("업로드할 파일을 선택해주세요.");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String storedFilename = UUID.randomUUID().toString() + extension;
            Path destinationFile = this.rootLocation.resolve(Paths.get(storedFilename)).normalize().toAbsolutePath();

            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
            log.info("파일 저장 완료: {}", storedFilename);

            // 파일 저장 후, 즉시 벡터 저장소 생성 및 로드
            this.createAndStoreVectors(storedFilename);

            return storedFilename;
        } catch (Exception e) {
            log.error("파일 저장 또는 벡터화에 실패했습니다.", e);
            throw new RuntimeException("Failed to store or vectorize file.", e);
        }
    }

    private void createAndStoreVectors(String filename) {
        try {
            Path filePath = rootLocation.resolve(filename).normalize();
            UrlResource resource = new UrlResource(filePath.toUri());

            // 1. PDF를 읽어 Document 객체로 변환
            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
            List<Document> documents = pdfReader.read();

            // 2. 텍스트를 의미있는 단위(chunk)로 분할
            TokenTextSplitter textSplitter = new TokenTextSplitter();
            List<Document> splitDocs = textSplitter.apply(documents);

            // 3. 인메모리 벡터 저장소 생성
            VectorStore vectorStore = SimpleVectorStore.builder(this.embeddingModel).build();

            // 4. 분할된 텍스트를 벡터로 변환하여 저장소에 추가
            vectorStore.add(splitDocs);

            // 5. 파일 이름과 벡터 저장소를 맵에 저장하여 관리
            vectorStoreMap.put(filename, vectorStore);
            log.info("벡터 저장소 생성 및 로드 완료: {}", filename);

        } catch (MalformedURLException e) {
            log.error("벡터 저장소 생성 실패 (파일 경로 오류): {}", filename, e);
        }
    }

    public String askQuestion(String filename, String question) {
        VectorStore vectorStore = vectorStoreMap.get(filename);
        if (vectorStore == null) {
            log.warn("요청된 파일에 대한 벡터 저장소가 존재하지 않습니다: {}", filename);
            return "죄송합니다. 먼저 해당 PDF 파일을 업로드하고 분석해야 합니다.";
        }

        // 1. 질문과 가장 유사한 텍스트 조각(문맥)을 벡터 저장소에서 검색
        List<Document> similarDocs = vectorStore.similaritySearch(question);

        // 2. 검색된 문맥을 하나의 문자열로 결합
        String context = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));

        // 3. AI에게 전달할 프롬프트 구성
        String prompt = """
            다음 문맥(context)을 참고하여 질문에 대해 답변해 주세요.
            문맥에서 답을 찾을 수 없는 경우, "문서에 관련 내용이 없습니다."라고 답변해 주세요.

            [문맥]
            %s

            [질문]
            %s
            """.formatted(context, question);

        ChatClient chatClient = chatClientBuilder.build();
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    public String summarize(String filename) {
        try {
            Path filePath = rootLocation.resolve(filename).normalize();
            UrlResource resource = new UrlResource(filePath.toUri());

            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
            List<Document> docs = pdfReader.read();
            String content = docs.stream().map(Document::getText).collect(Collectors.joining("\n"));

            String prompt = "다음 내용을 핵심만 간추려서 3~5줄로 요약해줘.:\n\n" + content;

            ChatClient chatClient = chatClientBuilder.build();
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

        } catch (MalformedURLException e) {
            log.error("파일 경로 변환 실패: {}", filename, e);
            throw new RuntimeException("Could not read file: " + filename, e);
        }
    }

    public String generateQuiz(String filename) {
        try {
            Path filePath = rootLocation.resolve(filename).normalize();
            UrlResource resource = new UrlResource(filePath.toUri());

            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
            List<Document> docs = pdfReader.read();
            String content = docs.stream().map(Document::getText).collect(Collectors.joining("\n"));

            String prompt = """
                당신은 퀴즈를 만드는 유용한 어시스턴트입니다.
                다음 텍스트를 기반으로 객관식 퀴즈 5개를 생성해 주세요.
                출력은 JSON 객체여야 합니다. JSON 객체는 "questions"라는 단일 키를 가져야 하며, 이 키의 값은 질문 객체의 배열입니다.
                각 질문 객체는 "question"(질문 텍스트), "options"(4개의 문자열 배열), "answer"(options 중 정답 문자열)라는 세 개의 키를 가져야 합니다.
                JSON 객체 외에는 어떤 텍스트도 포함하지 마세요.

                텍스트:
                %s
                """.formatted(content);

            ChatClient chatClient = chatClientBuilder.build();
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

        } catch (MalformedURLException e) {
            log.error("파일 경로 변환 실패: {}", filename, e);
            throw new RuntimeException("Could not read file: " + filename, e);
        }
    }
}
