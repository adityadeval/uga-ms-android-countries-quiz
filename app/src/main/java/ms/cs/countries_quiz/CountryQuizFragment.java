package ms.cs.countries_quiz;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.Random;

public class CountryQuizFragment extends Fragment {
    public static final String DEBUG_TAG = "CountryQuizFragment";
    public static final String NO_NEIGHBORS = "No neighbors";
    private static final String[] OPTION_LABELS = {"A", "B", "C", "D"};

    // Questions of the current quiz. They are created once per quiz by startNewQuiz() and are
    // static, so every page of the ViewPager2 shows a question of the same quiz, also after
    // its fragment has been destroyed and re-created.
    private static List<Question> continentQuizQuestions;
    private static List<Question> neighborQuizQuestions;
    private int questionNumber;

    public CountryQuizFragment() {
        // Required empty public constructor
    }

    // Selects the 6 countries of a new quiz and creates their questions.
    // This reads the database, so it must not be called on the main UI thread.
    public static void startNewQuiz(Context context) {
        Log.d( DEBUG_TAG, "startNewQuiz" );
        QuizManager quizManager_obj = new QuizManager(context);
        Map<String,List> quizQuestionsMap = quizManager_obj.startNewQuiz();
        continentQuizQuestions = quizQuestionsMap.get("continent");
        neighborQuizQuestions = quizQuestionsMap.get("neighbor");
        ScoreManager.resetScore();
    }

    // Discards the current quiz (a partial quiz is never stored in the database).
    public static void discardQuiz() {
        continentQuizQuestions = null;
        neighborQuizQuestions = null;
    }

    // Tells if the questions of a quiz are available, i.e. a quiz can be shown or continued.
    public static boolean isQuizInProgress() {
        return continentQuizQuestions != null && neighborQuizQuestions != null
                && continentQuizQuestions.size() == ScoreManager.NO_OF_COUNTRIES
                && neighborQuizQuestions.size() == ScoreManager.NO_OF_COUNTRIES;
    }

    public static CountryQuizFragment newInstance(int questionNumber) {
        CountryQuizFragment fragment = new CountryQuizFragment();
        Bundle args = new Bundle();
        args.putInt("questionNumber", questionNumber);
        fragment.setArguments(args);
        Log.d( DEBUG_TAG, "fragment:"+fragment );
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            questionNumber = getArguments().getInt("questionNumber");
        }
        Log.d( DEBUG_TAG, "onCreate, getArguments:"+questionNumber );
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d( DEBUG_TAG, "onCreateView" );
        View rootView = inflater.inflate(R.layout.activity_fragment, container, false);

        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView question1TextView = view.findViewById(R.id.textView3);
        RadioGroup radioGroup1 = view.findViewById(R.id.radioGroup1);

        TextView question2TextView = view.findViewById(R.id.textView4);
        RadioGroup radioGroup2 = view.findViewById(R.id.radioGroup2);

        if (!isQuizInProgress() || questionNumber < 0 || questionNumber >= continentQuizQuestions.size()) {
            return;
        }

        Log.d(DEBUG_TAG, "questionNumber: " + questionNumber);
        Question continentQuestion = continentQuizQuestions.get(questionNumber);
        question1TextView.setText(continentQuestion.getContinentQuestionText());

        // The answer choices of a question are selected and shuffled only once, the first time
        // the question is shown, so they stay the same when the user swipes back to the page
        // or rotates the device.
        if (continentQuestion.getOptions() == null) {
            // Get the correct continent and incorrect continents for the current question
            String correctContinent = continentQuestion.getCorrectContinent();
            List<String> incorrectContinents = new ArrayList<>(continentQuestion.getIncorrectContinents());

            // Create a list of all options (2 incorrect + 1 correct) and shuffle it
            List<String> allOptions = new ArrayList<>();
            Random random = new Random();

            // Add 2 random incorrect continents
            for (int i = 0; i < 2 && !incorrectContinents.isEmpty(); i++) {
                int randomIndex = random.nextInt(incorrectContinents.size());
                allOptions.add(incorrectContinents.get(randomIndex));
                incorrectContinents.remove(randomIndex);  // Avoid repeating options
            }
            allOptions.add(correctContinent);
            Collections.shuffle(allOptions);
            continentQuestion.setOptions(allOptions);
        }
        List<String> continentOptions = continentQuestion.getOptions();
        showOptions(radioGroup1, continentOptions, ScoreManager.getContinentAnswer(questionNumber));
        // Creating and displaying first question is done at this point

        radioGroup1.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton checked_rb_que1 = group.findViewById(checkedId);
            if (checked_rb_que1 == null || !checked_rb_que1.isChecked()) {
                return;
            }
            String continentAnswer = continentOptions.get(group.indexOfChild(checked_rb_que1));
            Log.d(DEBUG_TAG, "before calc continentAnswer: "+continentAnswer);
            int continent_score = calculateScore_continent(continentAnswer);
            // The selected answer and its score are kept in ScoreManager (not in the fragment),
            // so they are not lost when this page is destroyed.
            ScoreManager.recordContinentAnswer(questionNumber, continentAnswer, continent_score);
        });

        Question neighborQuestion = neighborQuizQuestions.get(questionNumber);
        String questionText = neighborQuestion.getNeighborQuestionText();
        Log.d(DEBUG_TAG, "questionText: " + questionText);
        question2TextView.setText(questionText);

        if (neighborQuestion.getOptions() == null) {
            // Get the correct neighbors and incorrect neighbors for the current question
            List<String> correctNeighbors = neighborQuestion.getCorrectNeighbor();
            List<String> incorrectNeighbors = new ArrayList<>(neighborQuestion.getIncorrectNeighbors());
            boolean hasNeighbors = correctNeighbors != null && !correctNeighbors.isEmpty();

            Log.d(DEBUG_TAG, "correctNeighbors: " + correctNeighbors);

            // Create a list of all options: 3 countries and "No neighbors".
            // If the country has neighbors, one of the 3 countries is a correct neighbor.
            List<String> allOptions = new ArrayList<>();
            Random random = new Random();

            // Add random incorrect neighbors
            int noOfIncorrect = hasNeighbors ? 2 : 3;
            for (int i = 0; i < noOfIncorrect && !incorrectNeighbors.isEmpty(); i++) {
                int randomIndex = random.nextInt(incorrectNeighbors.size());
                allOptions.add(incorrectNeighbors.get(randomIndex));
                incorrectNeighbors.remove(randomIndex);  // Avoid repeating options
            }

            // Add one correct neighbor if available
            if (hasNeighbors) {
                int correctIndex = random.nextInt(correctNeighbors.size());
                allOptions.add(correctNeighbors.get(correctIndex));
            }
            allOptions.add(NO_NEIGHBORS);
            Log.d(DEBUG_TAG, "allOptions: " + allOptions);
            // Shuffle the options
            Collections.shuffle(allOptions);
            neighborQuestion.setOptions(allOptions);
        }
        List<String> neighborOptions = neighborQuestion.getOptions();
        showOptions(radioGroup2, neighborOptions, ScoreManager.getNeighborAnswer(questionNumber));

        radioGroup2.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton checked_rb_que2 = group.findViewById(checkedId);
            if (checked_rb_que2 == null || !checked_rb_que2.isChecked()) {
                return;
            }
            String neighborAnswer = neighborOptions.get(group.indexOfChild(checked_rb_que2));
            Log.d(DEBUG_TAG, "before calc neighborAnswer: "+neighborAnswer);
            int neighbor_score = calculateScore_neighbor(neighborAnswer);
            ScoreManager.recordNeighborAnswer(questionNumber, neighborAnswer, neighbor_score);
        });
    }

    // Sets the radio button texts (labeled A, B, C, ...) based on the given list of options and
    // selects the answer that was already given for this question, if any.
    private void showOptions(RadioGroup radioGroup, List<String> options, String selectedAnswer) {
        for (int i = 0; i < radioGroup.getChildCount(); i++) {
            RadioButton radioButton = (RadioButton) radioGroup.getChildAt(i);
            if (i < options.size()) {
                radioButton.setText(OPTION_LABELS[i] + ". " + options.get(i));
                if (options.get(i).equals(selectedAnswer)) {
                    radioButton.setChecked(true);
                }
            } else {
                radioButton.setVisibility(View.GONE);
            }
        }
    }

    // Method to calculate the score of the continent question shown on this page
    private int calculateScore_continent(String continentAnswer) {
        Log.d(DEBUG_TAG, "calculateScore_continent");
        int score = 0;
        Question question = continentQuizQuestions.get(questionNumber);
        if (question.getCorrectContinent().equals(continentAnswer)) {
            Log.d("DEBUG_TAG", "Correct answer is " + question.getCorrectContinent() + "Selected answer" + continentAnswer);
            score++;
        }
        Log.d(DEBUG_TAG, "score: "+score);
        return score;
    }

    // Method to calculate the score of the neighbor question shown on this page
    private int calculateScore_neighbor(String neighborAnswer) {
        Log.d(DEBUG_TAG, "calculateScore_neighbor");
        int score = 0;
        Question question = neighborQuizQuestions.get(questionNumber);
        List<String> correctNeighbors = question.getCorrectNeighbor();
        if (correctNeighbors == null || correctNeighbors.isEmpty()) {
            // The country has no neighbors
            if (NO_NEIGHBORS.equals(neighborAnswer)) {
                score++;
            }
        } else if (correctNeighbors.contains(neighborAnswer)) {
            score++;
        }
        Log.d(DEBUG_TAG, "score: "+score);
        return score;
    }

    public static int getNumberOfQuestions() {
        return continentQuizQuestions != null ? continentQuizQuestions.size() : 0;
    }
}
