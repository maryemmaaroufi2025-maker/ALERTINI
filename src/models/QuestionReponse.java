package models;

import java.text.Normalizer;

/**
 * Une ligne de la base questions/reponses (questions_reponses.csv).
 * Si idZone est vide, la reponse est generale ; sinon elle ne concerne que cette zone
 * (c'est le cas des details sur les coupures).
 */
public class QuestionReponse {
    private String idQR;
    private String question;
    private String motsCles;   // mots-cles separes par des virgules
    private String reponse;
    private String idZone;     // "" = toutes les zones

    public QuestionReponse(String idQR, String question, String motsCles, String reponse, String idZone) {
        setIdQR(idQR);
        setQuestion(question);
        setMotsCles(motsCles);
        setReponse(reponse);
        setIdZone(idZone);
    }

    public String getIdQR() { return idQR; }
    public String getQuestion() { return question; }
    public String getMotsCles() { return motsCles; }
    public String getReponse() { return reponse; }
    public String getIdZone() { return idZone; }

    private static String obligatoire(String v, String nom) {
        if (v == null || v.trim().isEmpty()) throw new IllegalArgumentException(nom + " obligatoire");
        return v.trim();
    }
    public void setIdQR(String v) { this.idQR = obligatoire(v, "idQR"); }
    public void setQuestion(String v) { this.question = obligatoire(v, "question"); }
    public void setMotsCles(String v) { this.motsCles = obligatoire(v, "motsCles"); }
    public void setReponse(String v) { this.reponse = obligatoire(v, "reponse"); }
    public void setIdZone(String v) { this.idZone = (v == null) ? "" : v.trim(); }

    /** Vrai si la ligne est generale ou concerne la zone donnee. */
    public boolean concerneZone(String idZoneUtilisateur) {
        return idZone.isEmpty() || idZone.equals(idZoneUtilisateur);
    }

    /** Minuscules + suppression des accents et de la ponctuation. */
    public static String normaliser(String texte) {
        if (texte == null) return "";
        String s = Normalizer.normalize(texte.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return s.replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }

    /**
     * Score : 10 points par mot-cle trouve + 1 point par mot (4 lettres et +) de la question
     * de reference retrouve dans le texte (departage). Vaut 0 si aucun mot-cle ne correspond.
     */
    public int calculerScore(String texteSaisi) {
        String texte = " " + normaliser(texteSaisi) + " ";
        int trouves = 0;
        for (String mot : motsCles.split(",")) {
            String m = normaliser(mot);
            if (!m.isEmpty() && texte.contains(" " + m + " ")) trouves++;
        }
        if (trouves == 0) return 0;
        int recouvrement = 0;
        for (String mot : normaliser(question).split(" "))
            if (mot.length() >= 4 && texte.contains(" " + mot + " ")) recouvrement++;
        return trouves * 10 + recouvrement;
    }

    public boolean correspondA(String texteSaisi) { return calculerScore(texteSaisi) > 0; }

    @Override
    public String toString() { return idQR + " : " + question; }
}
