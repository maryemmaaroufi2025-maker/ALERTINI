package Service;

import models.Meteo;
import models.QuestionReponse;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;
import java.util.ArrayList;

public class ChatBotGestionnaire {
    private ArrayList<QuestionReponse> questionsReponses;
    private ArrayList<Meteo> meteos;


    public ChatBotGestionnaire() {
        this.questionsReponses = new ArrayList<>();
        this.meteos = new ArrayList<>();

    }

    public ArrayList<QuestionReponse> getQuestionsReponses() {

        return questionsReponses;
    }

    public ArrayList<Meteo> getMeteos() {

        return meteos;
    }


    public void chargerQuestionsReponses() throws Exception {
        FileReader fr = new FileReader("data/questions_reponses.csv");        BufferedReader br = new BufferedReader(fr);
        String ligne = br.readLine();

        ligne = br.readLine();
        while (ligne != null) {
            if (!ligne.equals("")) {
                String idQR = extraireChamp(ligne, 1);
                String question = extraireChamp(ligne, 2);
                String motsCles = extraireChamp(ligne, 3);
                String reponse = extraireChamp(ligne, 4);
                String idZone = extraireChamp(ligne, 5);

                QuestionReponse qr = new QuestionReponse(idQR, question, motsCles, reponse, idZone);
                questionsReponses.add(qr);
            }
            ligne = br.readLine();
        }

        br.close();
        fr.close();
    }

    public void chargerMeteo() throws Exception {
        FileReader fr = new FileReader("data/meteo.csv");
        BufferedReader br = new BufferedReader(fr);
        String ligne = br.readLine();

        ligne = br.readLine();
        while (ligne != null) {
            if (!ligne.equals("")) {
                String idMeteo = extraireChamp(ligne, 1);
                String idZone = extraireChamp(ligne, 2);
                String gouvernorat = extraireChamp(ligne, 3);
                String delegation = extraireChamp(ligne, 4);
                String tempTexte = extraireChamp(ligne, 5);
                String condition = extraireChamp(ligne, 6);
                String dateMaj = extraireChamp(ligne, 7);

                double temperatureC = Double.parseDouble(tempTexte);
                Meteo m = new Meteo(idMeteo, idZone, gouvernorat, delegation, temperatureC, condition, dateMaj, "");
                meteos.add(m);
            }
            ligne = br.readLine();
        }

        br.close();
        fr.close();
    }



    private String extraireChamp(String ligne, int numeroColonne) {
        int colonneActuelle = 1;
        String resultat = "";

        for (int i = 0; i < ligne.length(); i++) {
            char c = ligne.charAt(i);
            if (c == ';') {
                colonneActuelle = colonneActuelle + 1;
            } else {
                if (colonneActuelle == numeroColonne) {
                    resultat = resultat + c;
                }
            }
        }

        return resultat;
    }
    public void ajouterQuestionReponse(QuestionReponse qr) {
        if (qr != null) {
            questionsReponses.add(qr);
        }
    }

    public void ajouterMeteo(Meteo m) {
        if (m != null) {
            meteos.add(m);
        }
    }

    public String repondre(String questionUtilisateur) {
        if (questionUtilisateur == null || questionUtilisateur.equals("")) {
            return "Veuillez poser une question";
        }

        String qMinuscule = questionUtilisateur.toLowerCase();

        // Si la  question  tape par le user est identique a une question de la base de donnees
        for (int i = 0; i < questionsReponses.size(); i++) {
            QuestionReponse qr = questionsReponses.get(i);
            String qBase = qr.getQuestion().toLowerCase();

            if (qBase.equals(qMinuscule)) {
                return qr.getReponse();
            }
        }

        // Si Mot-cle de la base de donnee  existe  dans la question de l user
        for (int i = 0; i < questionsReponses.size(); i++) {
            QuestionReponse qr = questionsReponses.get(i);
            String mots = qr.getMotsCles().toLowerCase();

            if (!mots.equals("") && qMinuscule.contains(mots)) {
                return qr.getReponse();
            }
        }

        return "Alertini ne peut pas répondre à toutes vos questions Pour Le Moment ";
    }
    public String afficherMeteoSelonZone(String idZone) {
        if (idZone == null || idZone.equals("")) {
            return "Aucune zone sélectionnée";
        }

        for (int i = 0; i < meteos.size(); i++) {
            Meteo m = meteos.get(i);
            if (m.getIdZone().equals(idZone)) {
                String dateTexte = m.getDateMaj();
                if (dateTexte != null && !dateTexte.equals("")) {
                    LocalDate dateMeteo = LocalDate.parse(dateTexte, Meteo.FORMAT_DATE);
                    if (!LocalDate.now().isAfter(dateMeteo)) {
                        return m.getGouvernorat() + " - " + m.getDelegation()
                                + " : " + m.getTemperatureC() + " °C - "
                                + m.getCondition() + " (" + dateTexte + ")";
                    }
                }
            }
        }

        return "Pas de donnée pour le moment pour cette date";
    }



    public ArrayList<String> getListeQuestions() {
        ArrayList<String> liste = new ArrayList<>();
        for (int i = 0; i < questionsReponses.size(); i++) {
            QuestionReponse qr = questionsReponses.get(i);
            String q = qr.getQuestion();
            if (q != null && !q.equals("")) {
                liste.add(q);
            }
        }
        return liste;
    }

    public ArrayList<Meteo> getListeMeteo() {
        ArrayList<Meteo> resultat = new ArrayList<Meteo>();

        if (this.meteos == null) {
            return resultat;
        }

        for (int i = 0; i < this.meteos.size(); i++) {
            resultat.add(this.meteos.get(i));
        }

        return resultat;
    }


}

