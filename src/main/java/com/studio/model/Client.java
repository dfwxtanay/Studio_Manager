package com.studio.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Client implements Serializable {

    private static final long serialVersionUID = 1L;

    private String clientId;
    private String name;
    private String email;
    private String phone;         
    private String editorName;    

    private ArrayList<Project> projects;

  
    public Client(String clientId, String name, String email,
                  String phone, String editorName) {
        this.clientId   = clientId;
        this.name       = name;
        this.email      = email;
        this.phone      = phone;
        this.editorName = editorName;
        this.projects   = new ArrayList<>();
    }

    //getters method

    public String            getClientId()   { return clientId; }
    public String            getName()       { return name; }
    public String            getEmail()      { return email; }
    public String            getPhone()      { return phone; }
    public String            getEditorName() { return editorName; }
    public ArrayList<Project> getProjects()  { return projects; }

    //setters method

    public void setClientId(String clientId)     { this.clientId = clientId; }
    public void setName(String name)             { this.name = name; }
    public void setEmail(String email)           { this.email = email; }
    public void setPhone(String phone)           { this.phone = phone; }
    public void setEditorName(String editorName) { this.editorName = editorName; }


  
    public void addProject(Project p) {
        projects.add(p); //add project
    }

    public boolean removeProject(String projectId) { //delete project
        return projects.removeIf(p -> p.getProjectId().equalsIgnoreCase(projectId));
    }

    public Project findProject(String projectId) {
        for (Project p : projects) {
            if (p.getProjectId().equalsIgnoreCase(projectId)) return p;
        }
        return null;
    }


    public long countByStatus(ProjectStatus status) {
        return projects.stream().filter(p -> p.getStatus() == status).count();
    }


    public List<Project> getAllProjects() {
        return projects;
    }

    @Override
    public String toString() {
        return name + " (" + clientId + ") — Editor: " + editorName
             + " | Projects: " + projects.size();
    }
}
