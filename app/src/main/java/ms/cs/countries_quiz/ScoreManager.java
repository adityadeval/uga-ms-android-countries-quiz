package ms.cs.countries_quiz;

/**
 * Holds the progress of the current quiz: the answer chosen for every question, the point it
 * earned, the current score and how many questions have been answered so far.
 * The data is static, so it survives the fragments of the ViewPager2 being destroyed and
 * re-created while the user swipes, and the activity being re-created on an orientation change.
 */
public class ScoreManager {
    // Number of countries in one quiz. Every country has a continent and a neighbor question.
    public static final int NO_OF_COUNTRIES = 6;

    // Answer chosen for each question (null if not answered yet). Index = page number in the quiz.
    private static String[] continentAnswers = new String[NO_OF_COUNTRIES];
    private static String[] neighborAnswers = new String[NO_OF_COUNTRIES];

    // Point earned by each answer (1 = correct, 0 = wrong or not answered).
    private static int[] continentScores = new int[NO_OF_COUNTRIES];
    private static int[] neighborScores = new int[NO_OF_COUNTRIES];

    // True once the result of the current quiz has been stored in the quizresults table.
    private static boolean resultSaved = false;

    // Records the answer chosen for the continent question on the given page.
    // Choosing another answer on the same page replaces the earlier one.
    public static void recordContinentAnswer(int questionNumber, String answer, int score) {
        continentAnswers[questionNumber] = answer;
        continentScores[questionNumber] = score;
    }

    // Records the answer chosen for the neighbor question on the given page.
    public static void recordNeighborAnswer(int questionNumber, String answer, int score) {
        neighborAnswers[questionNumber] = answer;
        neighborScores[questionNumber] = score;
    }

    public static String getContinentAnswer(int questionNumber) {
        return continentAnswers[questionNumber];
    }

    public static String getNeighborAnswer(int questionNumber) {
        return neighborAnswers[questionNumber];
    }

    // Current score = number of correct answers given so far.
    public static int getTotalScore() {
        int totalScore = 0;
        for (int i = 0; i < NO_OF_COUNTRIES; i++) {
            totalScore += continentScores[i] + neighborScores[i];
        }
        return totalScore;
    }

    // Number of questions answered so far.
    public static int getQuestionsAnswered() {
        int questionsAnswered = 0;
        for (int i = 0; i < NO_OF_COUNTRIES; i++) {
            if (continentAnswers[i] != null) {
                questionsAnswered++;
            }
            if (neighborAnswers[i] != null) {
                questionsAnswered++;
            }
        }
        return questionsAnswered;
    }

    // Total number of questions in a quiz.
    public static int getNumberOfQuestions() {
        return 2 * NO_OF_COUNTRIES;
    }

    public static boolean isResultSaved() {
        return resultSaved;
    }

    public static void setResultSaved(boolean saved) {
        resultSaved = saved;
    }

    // Called when a new quiz starts.
    public static void resetScore() {
        continentAnswers = new String[NO_OF_COUNTRIES];
        neighborAnswers = new String[NO_OF_COUNTRIES];
        continentScores = new int[NO_OF_COUNTRIES];
        neighborScores = new int[NO_OF_COUNTRIES];
        resultSaved = false;
    }
}
