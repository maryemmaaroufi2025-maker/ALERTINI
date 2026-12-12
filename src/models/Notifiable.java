package models;

//Cette interface impose un contrat commun à toutes les classes capables de générer un message d'alerte

public interface Notifiable {
    String genererAlerte();
}
