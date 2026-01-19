package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ollama;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

// IMPORTANTE: O Ollama devolve 20 campos extra (tempo, contexto, etc).
// Esta anotação diz ao Java para ignorar o que não conhecemos e evitar erros.
@JsonIgnoreProperties(ignoreUnknown = true)
public class OllamaResponse {

    private String model;

    @JsonProperty("response") // Mapeia o campo JSON "response" para esta variável
    private String response;

    private boolean done;

    public OllamaResponse() {}

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
}