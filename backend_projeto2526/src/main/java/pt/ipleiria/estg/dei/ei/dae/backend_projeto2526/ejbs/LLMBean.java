package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.Stateless;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ollama.OllamaRequest; // <--- Novo Import
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ollama.OllamaResponse; // <--- Novo Import

import java.io.File;
import java.io.IOException;

@Stateless
public class LLMBean {

    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";
    private static final String MODEL = "tinyllama";
    private static final boolean STREAM_ALL_AT_ONCE = false;
    private static final boolean STREAM_TYPEWRITER = false;

    public String generateSummaryFromPdf(String pdfFilePath) throws Exception {
        String rawText = extractTextFromPDF(pdfFilePath);

        if (rawText == null || rawText.trim().isEmpty()) {
            return "Não foi possível extrair texto do ficheiro.";
        }

        // Limpeza básica (Jackson trata do resto, mas removemos excesso de espaços)
        String cleanText = rawText.replaceAll("[\\r\\n]+", " ");

        // Truncar para não estourar a memória do TinyLlama
        if (cleanText.length() > 4000) {
            cleanText = cleanText.substring(0, 4000) + "...";
        }

        return callOllamaLocal(cleanText);
    }

    private String extractTextFromPDF(String filepath) throws IOException {
        File file = new File(filepath);
        if (!file.exists()) return null;
        try (PDDocument document = PDDocument.load(file)) {
            if (!document.isEncrypted()) {
                return new PDFTextStripper().getText(document);
            }
        }
        return null;
    }

    private String callOllamaLocal(String text) throws Exception {
        String prompt = "Resume este texto em 3 frases em Português: " + text;

        // 1. CRIAR O OBJETO (Muito mais seguro que concatenar Strings)
        OllamaRequest requestDTO = new OllamaRequest(MODEL, prompt, STREAM_ALL_AT_ONCE);

        Client client = ClientBuilder.newClient();
        try {
            // 2. ENVIAR O OBJETO (O JAX-RS converte para JSON automaticamente)
            Response response = client.target(OLLAMA_URL)
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.json(requestDTO));

            if (response.getStatus() == 200) {
                // 3. RECEBER O OBJETO (Conversão automática)
                OllamaResponse ollamaResponse = response.readEntity(OllamaResponse.class);
                return ollamaResponse.getResponse();
            } else {
                return "Erro no Docker Ollama: " + response.getStatus();
            }
        } catch (Exception e) {
            return "Erro de conexão: " + e.getMessage();
        } finally {
            client.close();
        }
    }
}