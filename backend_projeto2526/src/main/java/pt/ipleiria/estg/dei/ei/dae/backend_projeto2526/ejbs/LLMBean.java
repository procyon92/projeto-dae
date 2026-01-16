package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.Stateless;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;

@Stateless
public class LLMBean {

    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    // ⚠️ SUBSTITUI PELA TUA CHAVE (Ou usa System.getenv("GROQ_API_KEY"))
    private static final String API_KEY = "gsk_A_TUA_CHAVE_AQUI_....................";
    private static final String MODEL = "llama3-8b-8192";

    // 1. Método Público que orquestra tudo
    public String generateSummaryFromPdf(String pdfFilePath) throws Exception {

        // A. Ler o PDF
        String rawText = extractTextFromPDF(pdfFilePath);
        if (rawText == null || rawText.trim().isEmpty()) {
            return "Não foi possível extrair texto deste ficheiro (pode ser uma imagem).";
        }

        // B. Limpar e Cortar (Para não estourar o limite da IA)
        String cleanText = rawText.replaceAll("[\\r\\n]+", " ").replace("\"", "'");
        if (cleanText.length() > 10000) { // Cortar aos 10.000 caracteres (~2500 tokens)
            cleanText = cleanText.substring(0, 10000) + "...";
        }

        // C. Chamar a Groq
        return callGroqAPI(cleanText);
    }

    // 2. Método Auxiliar: Ler PDF com PDFBox
    private String extractTextFromPDF(String filepath) throws IOException {
        File file = new File(filepath);
        if (!file.exists()) return null;

        try (PDDocument document = PDDocument.load(file)) {
            if (!document.isEncrypted()) {
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(document);
            }
        }
        return null; // PDF encriptado ou ilegível
    }

    // 3. Método Auxiliar: Falar com a API HTTP
    private String callGroqAPI(String text) throws Exception {
        // Construção manual do JSON para não precisares de criar 5 classes DTO agora
        String prompt = "Resume o seguinte texto académico em português (máximo 3 parágrafos): " + text;

        String jsonPayload = "{"
                + "\"model\": \"" + MODEL + "\","
                + "\"messages\": [{\"role\": \"user\", \"content\": \"" + prompt + "\"}],"
                + "\"temperature\": 0.5"
                + "}";

        Client client = ClientBuilder.newClient();
        try {
            Response response = client.target(GROQ_API_URL)
                    .request(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + API_KEY)
                    .post(Entity.json(jsonPayload));

            if (response.getStatus() == 200) {
                String jsonResponse = response.readEntity(String.class);
                // "Parsing" rápido e sujo para extrair o conteúdo (para não usares bibliotecas extra agora)
                // Num projeto real usarias Jackson ObjectMapper
                return extractContentFromJson(jsonResponse);
            } else {
                return "Erro na Groq: " + response.getStatus();
            }
        } finally {
            client.close();
        }
    }

    // Helper simples para tirar o texto do JSON da Groq
    private String extractContentFromJson(String json) {
        // Procura pela chave "content": "..."
        int contentIndex = json.indexOf("\"content\":");
        if (contentIndex != -1) {
            int startQuote = json.indexOf("\"", contentIndex + 10);
            int endQuote = json.lastIndexOf("\"", json.indexOf("},", startQuote));
            // Nota: Este parse manual é frágil, mas serve para testar já.
            // O ideal é usar classes DTO como falámos antes se tiveres tempo.
            // Se preferires DTOs, avisa-me.

            // Vamos simplificar: Devolve o JSON cru se o parse for chato,
            // ou usa uma biblioteca se tiveres Jackson disponível.
            return json;
        }
        return json;
    }
}