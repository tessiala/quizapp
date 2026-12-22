package com.example.quizapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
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
    private List<Question> partie = new ArrayList<>();
    private final Random random = new Random();
    private int indexCourant = 0;
    private int score = 0;
    private boolean repondu = false;
    private boolean partieTerminee = false;

    private TextView textScore;
    private TextView textCounter;
    private TextView textCategorie;
    private TextView textQuestion;
    private TextView textFeedback;
    private ProgressBar progressBar;
    private Button buttonNext;
    private final Button[] buttonsOptions = new Button[4];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textScore = findViewById(R.id.textScore);
        textCounter = findViewById(R.id.textCounter);
        textCategorie = findViewById(R.id.textCategorie);
        textQuestion = findViewById(R.id.textQuestion);
        textFeedback = findViewById(R.id.textFeedback);
        progressBar = findViewById(R.id.progressBar);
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

        for (Button b : buttonsOptions) {
            b.setVisibility(View.GONE);
        }

        try {
            chargerQuestions();
            afficherDialogMode();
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

    private void afficherDialogMode() {
        new AlertDialog.Builder(this)
                .setTitle("Quiz Culture Générale")
                .setMessage("Choisissez le nombre de questions")
                .setPositiveButton("20 questions", (dialog, which) -> demarrePartie(20))
                .setNeutralButton("50 questions", (dialog, which) -> demarrePartie(50))
                .setCancelable(false)
                .show();
    }

    private void demarrePartie(int nombreQuestions) {
        Collections.shuffle(questions, random);
        partie = new ArrayList<>(questions.subList(0, Math.min(nombreQuestions, questions.size())));
        indexCourant = 0;
        score = 0;
        partieTerminee = false;
        progressBar.setMax(partie.size());
        for (Button b : buttonsOptions) {
            b.setVisibility(View.VISIBLE);
            b.setBackgroundResource(R.drawable.bg_option_normal);
        }
        afficherQuestion();
    }

    private void afficherQuestion() {
        repondu = false;
        Question q = partie.get(indexCourant);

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

        textCategorie.setText(q.categorie);
        textQuestion.setText(q.texte);
        for (int i = 0; i < 4; i++) {
            buttonsOptions[i].setText(q.options.get(i));
            buttonsOptions[i].setEnabled(true);
            buttonsOptions[i].setTextColor(getColor(R.color.text_primary));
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
        Question q = partie.get(indexCourant);
        boolean correct = position == q.bonneReponse;
        if (correct) {
            score++;
        }
        for (int i = 0; i < 4; i++) {
            buttonsOptions[i].setEnabled(false);
        }
        buttonsOptions[q.bonneReponse].setBackgroundResource(R.drawable.bg_option_correct);
        buttonsOptions[q.bonneReponse].setText("✔ " + q.options.get(q.bonneReponse));
        buttonsOptions[q.bonneReponse].setTextColor(getColor(R.color.correct));
        if (!correct) {
            buttonsOptions[position].setBackgroundResource(R.drawable.bg_option_wrong);
            buttonsOptions[position].setText("✘ " + q.options.get(position));
            buttonsOptions[position].setTextColor(getColor(R.color.wrong));
            textFeedback.setText("Mauvaise réponse.");
            textFeedback.setTextColor(getColor(R.color.wrong));
        } else {
            textFeedback.setText("Bonne réponse !");
            textFeedback.setTextColor(getColor(R.color.correct));
        }
        progressBar.setProgress(indexCourant + 1);
        majScore();
        buttonNext.setVisibility(View.VISIBLE);
        buttonNext.setText(indexCourant + 1 < partie.size() ? "Question suivante" : "Voir le score final");
    }

    private void onSuivant() {
        if (partieTerminee) {
            afficherDialogMode();
            return;
        }
        indexCourant++;
        if (indexCourant < partie.size()) {
            afficherQuestion();
        } else {
            afficherScoreFinal();
        }
    }

    private void afficherScoreFinal() {
        partieTerminee = true;
        textScore.setText("Score final");
        textCounter.setText("");
        textCategorie.setText("Partie terminée");
        textQuestion.setText("Bravo, partie terminée !");
        textFeedback.setText("Votre score : " + score + " / " + partie.size());
        textFeedback.setTextColor(getColor(R.color.primary));
        progressBar.setProgress(partie.size());
        for (Button b : buttonsOptions) {
            b.setVisibility(View.GONE);
        }
        buttonNext.setVisibility(View.VISIBLE);
        buttonNext.setText("Rejouer");
    }

    private void majScore() {
        textScore.setText("Score : " + score + " / " + partie.size());
        textCounter.setText("Question " + (indexCourant + 1) + " / " + partie.size());
    }
}
