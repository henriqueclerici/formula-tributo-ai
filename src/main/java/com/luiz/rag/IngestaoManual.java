package com.luiz.rag;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class IngestaoManual implements CommandLineRunner {

    private static final String TITULO_FAQ = "## Perguntas frequentes";

    private final VectorStore vectorStore;
    private final Resource documento;

    public IngestaoManual(VectorStore vectorStore,
                          @Value("classpath:formulas-tributo.md") Resource documento) {
        this.vectorStore = vectorStore;
        this.documento = documento;
    }

    @Override
    public void run(String... args) throws Exception {
        String conteudo = documento.getContentAsString(StandardCharsets.UTF_8)
                .replace("\r\n", "\n");

        String corpo = conteudo.replaceFirst("(?s)^---.*?---\\s*", "");

        List<Document> documentos = new ArrayList<>();

        for (String secao : corpo.split("(?m)^(?=## )")) {
            String limpa = secao
                    .replaceAll("(?m)^---\\s*$", "")
                    .replaceAll("(?m)^# .*$", "")
                    .trim();

            if (!limpa.startsWith("## ")) {
                continue;
            }

            String titulo = limpa.lines().findFirst().orElse("").substring(3);

            if (limpa.startsWith(TITULO_FAQ)) {
                // O FAQ é grande demais para um chunk só: uma pergunta por chunk
                for (String pergunta : limpa.split("(?m)^(?=\\*\\*.*\\?\\*\\*\\s*$)")) {
                    if (pergunta.startsWith("**")) {
                        documentos.add(criar(pergunta.trim(), "FAQ: " + pergunta.lines().findFirst().orElse("")));
                    }
                }
            } else {
                documentos.add(criar(limpa, titulo));
            }
        }

        vectorStore.add(documentos);
        System.out.println("Documentação carregada: " + documentos.size() + " trechos indexados.");
    }

    private Document criar(String texto, String secao) {
        return new Document(texto, Map.of("fonte", "formulas-tributo", "secao", secao));
    }
}