package com.studio.service;

import com.studio.model.*;
import com.studio.util.FileHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

//MANAGES CLIENT & WHICH PROJECT IS MADE
public class StudioManager {

    //LIST OF ALL CLIENTS
    private ArrayList<Client> clients;

    public StudioManager() {
        this.clients = new ArrayList<>();
    }

   //NEW CLIENT ADDED (IF NOT EXCEPTION RAISED)
    public void addClient(Client client) {
        for (Client c : clients) {
            if (c.getClientId().equalsIgnoreCase(client.getClientId())) {
                throw new IllegalArgumentException(
                        "Client ID '" + client.getClientId() + "' already exists.");
            }
        }
        clients.add(client);
    }

  //ALL CLIENTS
    public List<Client> getAllClients() {
        return clients;
    }
//FIND CLIENT
    public Client findClientById(String clientId) {
        for (Client c : clients) {
            if (c.getClientId().equalsIgnoreCase(clientId)) return c;
        }
        return null;
    }
//FIND BY NAME
    public List<Client> searchClientsByName(String query) {
        String lower = query.toLowerCase();
        return clients.stream()
                .filter(c -> c.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

   //DELETE CLIENT OPERATION
    public boolean removeClient(String clientId) {
        return clients.removeIf(c -> c.getClientId().equalsIgnoreCase(clientId));
    }

    //DELETE PROJECT OPERATION
    public boolean removeProject(String projectId) {
        for (Client c : clients) {
            if (c.removeProject(projectId)) return true;
        }
        return false;
    }

    //NEW PROJECT ADDED (IF NOT EXCEPTION RAISED)
    public void addProject(String clientId, Project project) {
        Client client = findClientById(clientId);
        if (client == null) {
            throw new IllegalArgumentException("Client ID '" + clientId + "' not found.");
        }
      // DUPLICATE IDS CHECKED
        for (Client c : clients) {
            if (c.findProject(project.getProjectId()) != null) {
                throw new IllegalArgumentException(
                        "Project ID '" + project.getProjectId() + "' already exists.");
            }
        }
        project.setClientId(clientId);
        client.addProject(project);
    }

  //STATUS UPDATE
    public boolean updateProjectStatus(String projectId, ProjectStatus newStatus) {
        for (Client c : clients) {
            Project p = c.findProject(projectId);
            if (p != null) {
                p.setStatus(newStatus);
                return true;
            }
        }
        return false;
    }

  // CLIENT NOTES 
    public boolean updateClientNotes(String projectId, String notes) {
        for (Client c : clients) {
            Project p = c.findProject(projectId);
            if (p != null) {
                p.setClientNotes(notes);
                return true;
            }
        }
        return false;
    }

 
    public Project findProjectById(String projectId) {
        for (Client c : clients) {
            Project p = c.findProject(projectId);
            if (p != null) return p;
        }
        return null;
    }


    public List<Project> getAllProjects() {
        List<Project> all = new ArrayList<>();
        for (Client c : clients) all.addAll(c.getAllProjects());
        return all;
    }

//ALL PROJECTS OF CLIENT
    public List<Project> getProjectsForClient(String clientId) {
        Client c = findClientById(clientId);
        return c == null ? new ArrayList<>() : c.getAllProjects();
    }

 //ALL PROJECTS BY STATUS
    public List<Project> getProjectsByStatus(ProjectStatus status) {
        return getAllProjects().stream()
                .filter(p -> p.getStatus() == status)
                .collect(Collectors.toList());
    }

//DASHBOARD
    public int totalClients()   { return clients.size(); }
    public int totalProjects()  { return getAllProjects().size(); }

    public long countByStatus(ProjectStatus status) {
        return getAllProjects().stream().filter(p -> p.getStatus() == status).count();
    }
//SAVES TO DISK - CLIENT & PRJECT DATA
    public void saveData() throws IOException {
        FileHandler.saveClients(clients);
    }

//LOADS CLIENT & PROJECT DATA
    public void loadData() throws IOException, ClassNotFoundException {
        clients = FileHandler.loadClients();
    }
}
