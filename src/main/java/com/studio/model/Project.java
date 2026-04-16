package com.studio.model;

import java.io.Serializable;
import java.time.LocalDate;

// SINGLE VIDEO PROJECT BELONGING TO CLIENT
public class Project implements Serializable {

    private static final long serialVersionUID = 2L;

    private String        projectId;
    private String        projectName;
    private ContentType   contentType;

    private LocalDate     deadline;       // DUE OF THE EDIT
    private LocalDate     postedDate;     // DATE OF POST 

    private ProjectStatus status;

    private String        clientNotes;    //CLIENT - EDITOR -> COMMUNICATION

    private String        clientId;       // OWNER -> FK → Client.clientId

   
    public Project(String projectId, String projectName, ContentType contentType,
                   LocalDate deadline, String clientId) {
        this.projectId   = projectId;
        this.projectName = projectName;
        this.contentType = contentType;
        this.deadline    = deadline;
        this.clientId    = clientId;
        this.status      = ProjectStatus.PENDING;
        this.clientNotes = "";
        this.postedDate  = null;
    }
//GETTERS
    public String        getProjectId()   { return projectId; }
    public String        getProjectName() { return projectName; }
    public ContentType   getContentType() { return contentType; }
    public LocalDate     getDeadline()    { return deadline; }
    public LocalDate     getPostedDate()  { return postedDate; }
    public ProjectStatus getStatus()      { return status; }
    public String        getClientNotes() { return clientNotes; }
    public String        getClientId()    { return clientId; }
//SETTERS
    public void setProjectId(String projectId)       { this.projectId = projectId; }
    public void setProjectName(String projectName)   { this.projectName = projectName; }
    public void setContentType(ContentType ct)       { this.contentType = ct; }
    public void setDeadline(LocalDate deadline)      { this.deadline = deadline; }
    public void setPostedDate(LocalDate postedDate)  { this.postedDate = postedDate; }
    public void setStatus(ProjectStatus status)      { this.status = status; }
    public void setClientNotes(String clientNotes)   { this.clientNotes = clientNotes; }
    public void setClientId(String clientId)         { this.clientId = clientId; }

    public String getDeadlineDisplay() {
        return deadline != null ? deadline.toString() : "—";
    }

    public String getPostedDateDisplay() {
        return postedDate != null ? postedDate.toString() : "Not posted";
    }

    @Override
    public String toString() {
        return "[" + projectId + "] " + projectName + " | " + contentType
             + " | Due: " + getDeadlineDisplay() + " | " + status;
    }
}
