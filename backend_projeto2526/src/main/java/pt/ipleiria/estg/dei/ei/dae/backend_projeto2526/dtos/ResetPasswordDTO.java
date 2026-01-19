package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

public class ResetPasswordDTO implements Serializable {

    @NotBlank
    private String token;

    @NotBlank
    private String newPassword;

    @NotBlank
    private String confirmationPassword;

    public ResetPasswordDTO() {
    }

    public ResetPasswordDTO(String token, String newPassword, String confirmationPassword) {
        this.token = token;
        this.newPassword = newPassword;
        this.confirmationPassword = confirmationPassword;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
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