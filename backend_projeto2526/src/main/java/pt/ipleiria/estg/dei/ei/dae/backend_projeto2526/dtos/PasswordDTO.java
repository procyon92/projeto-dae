package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import java.io.Serializable;

public class PasswordDTO implements Serializable {

    // Necessária para re-autenticar o utilizador antes da mudança (Segurança)
    private String currentPassword;

    // A nova password desejada
    private String newPassword;

    // A confirmação para garantir que não houve erro de escrita (Exigido na Ficha 7)
    private String confirmationPassword;

    public PasswordDTO() {
    }

    public PasswordDTO(String currentPassword, String newPassword, String confirmationPassword) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
        this.confirmationPassword = confirmationPassword;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getConfirmationPassword() {
        return confirmationPassword;
    }

    public void setConfirmationPassword(String confirmationPassword) {
        this.confirmationPassword = confirmationPassword;
    }
}