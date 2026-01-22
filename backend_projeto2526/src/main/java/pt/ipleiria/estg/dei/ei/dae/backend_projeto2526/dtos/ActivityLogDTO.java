package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.ActivityLog;

import java.io.Serializable;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ActivityLogDTO implements Serializable {

    private long id;
    private String timestamp;
    private String type;
    private String description;
    private String username;

    // Novos campos para ligar o log à publicação (podem ser null)
    private Long publicacaoId;
    private String publicacaoTitulo;

    public ActivityLogDTO() {
    }

    public ActivityLogDTO(long id, String timestamp, String type, String description, String username,
            Long publicacaoId, String publicacaoTitulo) {
        this.id = id;
        this.timestamp = timestamp;
        this.type = type;
        this.description = description;
        this.username = username;
        this.publicacaoId = publicacaoId;
        this.publicacaoTitulo = publicacaoTitulo;
    }

    public static ActivityLogDTO from(ActivityLog activityLog) {
        // Verificar se existe publicação associada para evitar NullPointerException
        Long pubId = null;
        String pubTitulo = null;

        if (activityLog.getPublicacao() != null) {
            pubId = activityLog.getPublicacao().getId();
            pubTitulo = activityLog.getPublicacao().getTitulo();
        }

        return new ActivityLogDTO(
                activityLog.getId(),
                activityLog.getTimestamp().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
                activityLog.getType(),
                activityLog.getDescription(),
                activityLog.getUser().getUsername(),
                pubId,
                pubTitulo);
    }

    public static List<ActivityLogDTO> from(List<ActivityLog> activityLogs) {
        return activityLogs.stream().map(ActivityLogDTO::from).collect(Collectors.toList());
    }

    // Getters e Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getPublicacaoId() {
        return publicacaoId;
    }

    public void setPublicacaoId(Long publicacaoId) {
        this.publicacaoId = publicacaoId;
    }

    public String getPublicacaoTitulo() {
        return publicacaoTitulo;
    }

    public void setPublicacaoTitulo(String publicacaoTitulo) {
        this.publicacaoTitulo = publicacaoTitulo;
    }
}