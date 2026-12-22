package com.example.quizapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static class Question {
        String categorie;
        String texte;
        List<String> options;
        int bonneReponse;
    }

    private final List<Question> questions = new ArrayList<>();
    private final Random random = new Random();
    private int indexCourant = 0;
    private int score = 0;
    private boolean repondu = false;
    private boolean partieTerminee = false;

    private TextView textScore;
    private TextView textQuestion;
    private TextView textFeedback;
    private Button buttonNext;
    private final Button[] buttonsOptions = new Button[4];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textScore = findViewById(R.id.textScore);
        textQuestion = findViewById(R.id.textQuestion);
        textFeedback = findViewById(R.id.textFeedback);
        buttonNext = findViewById(R.id.buttonNext);
        buttonsOptions[0] = findViewById(R.id.buttonOption1);
        buttonsOptions[1] = findViewById(R.id.buttonOption2);
        buttonsOptions[2] = findViewById(R.id.buttonOption3);
        buttonsOptions[3] = findViewById(R.id.buttonOption4);

        for (int i = 0; i < 4; i++) {
            final int position = i;
            buttonsOptions[i].setOnClickListener(v -> onOptionChoisie(position));
        }
        buttonNext.setOnClickListener(v -> onSuivant());

        try {
            chargerQuestions();
            demarrePartie();
        } catch (Exception e) {
            textQuestion.setText("Erreur de chargement des questions.");
        }
    }

    private void chargerQuestions() throws Exception {
        InputStream is = getAssets().open("questions.json");
        StringBuilder sb = new StringBuilder();
        byte[] buffer = new byte[4096];
        int lu;
        while ((lu = is.read(buffer)) != -1) {
            sb.append(new String(buffer, 0, lu, StandardCharsets.UTF_8));
        }
        is.close();

        JSONArray tableau = new JSONArray(sb.toString());
        for (int i = 0; i < tableau.length(); i++) {
            JSONObject jo = tableau.getJSONObject(i);
            Question q = new Question();
            q.categorie = jo.optString("categorie", "Divers");
            q.texte = jo.getString("question");
            JSONArray opts = jo.getJSONArray("options");
            q.options = new ArrayList<>();
            for (int j = 0; j < opts.length(); j++) {
                q.options.add(opts.getString(j));
            }
            q.bonneReponse = jo.getInt("reponse");
            questions.add(q);
        }
    }

    private void demarrePartie() {
        Collections.shuffle(questions, random);
        indexCourant = 0;
        score = 0;
        partieTerminee = false;
        for (Button b : buttonsOptions) {
            b.setVisibility(View.VISIBLE);
        }
        afficherQuestion();
    }

    private void afficherQuestion() {
        repondu = false;
        Question q = questions.get(indexCourant);

        List<String> originales = new ArrayList<>(q.options);
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < originales.size(); i++) {
            positions.add(i);
        }
        Collections.shuffle(positions, random);
        q.options.clear();
        for (int p : positions) {
            q.options.add(originales.get(p));
        }
        q.bonneReponse = positions.indexOf(q.bonneReponse);

        textQuestion.setText(q.categorie + " — " + q.texte);
        for (int i = 0; i < 4; i++) {
            buttonsOptions[i].setText(q.options.get(i));
            buttonsOptions[i].setEnabled(true);
        }
        textFeedback.setText("");
        buttonNext.setVisibility(View.GONE);
        majScore();
    }

    private void onOptionChoisie(int position) {
        if (repondu) {
            return;
        }
        repondu = true;
        Question q = questions.get(indexCourant);
        boolean correct = position == q.bonneReponse;
        if (correct) {
            score++;
        }
        for (int i = 0; i < 4; i++) {
            buttonsOptions[i].setEnabled(false);
        }
        buttonsOptions[q.bonneReponse].setText("✔ " + q.options.get(q.bonneReponse));
        if (!correct) {
            buttonsOptions[position].setText("✘ " + q.options.get(position));
        }
        textFeedback.setText(correct ? "Bonne réponse !" : "Mauvaise réponse.");
        majScore();
        buttonNext.setVisibility(View.VISIBLE);
        buttonNext.setText(indexCourant + 1 < questions.size() ? "Question suivante" : "Voir le score final");
    }

    private void onSuivant() {
        if (partieTerminee) {
            demarrePartie();
            return;
        }
        indexCourant++;
        if (indexCourant < questions.size()) {
            afficherQuestion();
        } else {
            afficherScoreFinal();
        }
    }

    private void afficherScoreFinal() {
        partieTerminee = true;
        textScore.setText("Score final");
        textQuestion.setText("Partie terminée !");
        textFeedback.setText("Votre score : " + score + " / " + questions.size());
        for (Button b : buttonsOptions) {
            b.setVisibility(View.GONE);
        }
        buttonNext.setVisibility(View.VISIBLE);
        buttonNext.setText("Rejouer");
    }

    private void majScore() {
        textScore.setText("Score : " + score + " / " + questions.size()
                + "   (question " + (indexCourant + 1) + ")");
    }
}
