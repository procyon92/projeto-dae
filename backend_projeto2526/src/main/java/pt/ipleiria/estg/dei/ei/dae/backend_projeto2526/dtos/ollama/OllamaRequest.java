package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ollama;

public class OllamaRequest {
    private String model;
    private String prompt;
    private boolean stream;

    // Construtor vazio (obrigatório para JSON)
    public OllamaRequest() {}

    public OllamaRequest(String model, String prompt, boolean stream) {
        this.model = model;
        this.prompt = prompt;
        this.stream = stream;
    }

    // Getters e Setters
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }
    public boolean isStream() { return stream; }
    public void setStream(boolean stream) { this.stream = stream; }
}