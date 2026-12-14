package models;

import java.text.Normalizer;


public class QuestionReponse {
    private String idQR;
    private String question;
    private String motsCles;
    private String reponse;
    private String idZone;

    public QuestionReponse(String idQR, String question, String motsCles, String reponse, String idZone) {
        this.idQR = idQR;
        setQuestion(question);
        setMotsCles(motsCles);
        setReponse(reponse);
        this.idZone = idZone;
    }

    public String getIdQR() {
        return idQR;
    }

    public String getQuestion() {
        return question;
    }

    public String getMotsCles() {
        return motsCles;
    }

    public String getReponse() {
        return reponse;
    }

    public String getIdZone() {
        return idZone;
    }


    public void setQuestion(String question) {
        if (question == null || question.equals("")) {
            this.question = "Non Disponible";
        } else {
            this.question = question;
        }
    }

    public void setMotsCles(String motsCles) {
        if (motsCles == null || motsCles.equals("")) {
            this.motsCles = "Non Disponible";
        } else {
            this.motsCles = motsCles;
        }
    }

    public void setReponse(String reponse) {
        if (reponse == null || reponse.equals("")) {
            this.reponse = "Non Disponible";
        } else {
            this.reponse = reponse;
        }
    }


}