package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class UserImportDTO implements Serializable {
    
    private int totalProcessed;
    private int successCount;
    private List<String> errorMessages;

    public UserImportDTO() {
        this.errorMessages = new ArrayList<>();
    }

    public UserImportDTO(int totalProcessed, int successCount, List<String> errorMessages) {
        this.totalProcessed = totalProcessed;
        this.successCount = successCount;
        this.errorMessages = errorMessages;
    }

    public int getTotalProcessed() {
        return totalProcessed;
    }

    public void setTotalProcessed(int totalProcessed) {
        this.totalProcessed = totalProcessed;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public List<String> getErrorMessages() {
        return errorMessages;
    }

    public void setErrorMessages(List<String> errorMessages) {
        this.errorMessages = errorMessages;
    }
    
    // Método auxiliar útil para adicionar erros durante o processamento
    public void addErrorMessage(String message) {
        if (this.errorMessages == null) {
            this.errorMessages = new ArrayList<>();
        }
        this.errorMessages.add(message);
    }
}