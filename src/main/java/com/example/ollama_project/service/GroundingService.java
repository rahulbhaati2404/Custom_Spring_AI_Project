package com.example.ollama_project.service;

import com.example.ollama_project.dto.UserInput;
import org.springframework.core.io.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import jakarta.annotation.PostConstruct;
import java.util.List;
import org.springframework.ai.document.Document;
import java.util.stream.Collectors;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;


@Slf4j
@Service
public class GroundingService {

    private final ChatClient chatClient;
    private final SimpleVectorStore vectorStore;

    @Value("classpath:/pdffiles/*.pdf")
    private Resource[] pdfResources;

    public GroundingService(ChatClient.Builder builder, EmbeddingModel embeddingModel) {
        this.vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        this.chatClient = builder
                .build();
    }


    public Object rag(UserInput userInput) {
        var relatedDocuments = vectorStore.similaritySearch(userInput.prompt());

        String context = relatedDocuments.stream()
                .map(doc -> doc.getText())
                .collect(Collectors.joining("\n----------------\n"));


        String systemMessage = """
            You are a helpful assistant. Use the provided context to answer the question.
            If the answer isn't in the context, say you don't know.
            
            CONTEXT:
            %s
            """.formatted(context);

        return chatClient.prompt()
                .system(systemMessage)
                .user(userInput.prompt())
                .call()
                .content();
    }

    //Uncomment this if using RAG
    /*
    @PostConstruct
    public void init() {
        if (pdfResources != null) {
            for (Resource pdf : pdfResources) {
                var reader = new PagePdfDocumentReader(pdf);
                var splitter = new TokenTextSplitter();
                vectorStore.accept(splitter.apply(reader.get()));
            }
        }
    }

 */
//Uncomment this if using RAG
    /*
    @PostConstruct
    public void init() {
        if (pdfResources != null) {
            for (Resource pdf : pdfResources) {
                try {
                    var reader = new PagePdfDocumentReader(pdf);

                    // Using the 6-parameter constructor to satisfy the compiler
                    var splitter = new TokenTextSplitter(800, 350, 100, 80, true, List.of());

                    List<Document> documents = reader.get();
                    List<Document> chunks = splitter.apply(documents);

                    vectorStore.accept(chunks);
                    log.info("Indexed {} chunks from {}", chunks.size(), pdf.getFilename());
                } catch (Exception e) {
                    log.error("Error processing PDF {}: {}", pdf.getFilename(), e.getMessage());
                }
            }
        }
    }

     */
}