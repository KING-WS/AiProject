package edu.sm.app.springai.service3;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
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
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PdfService {

    private final Path rootLocation = Paths.get("src/main/resources/pdf_uploads");
    private final ChatClient.Builder chatClientBuilder;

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
            return storedFilename;
        } catch (IOException e) {
            log.error("파일 저장에 실패했습니다.", e);
            throw new RuntimeException("Failed to store file.", e);
        }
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
