package ms.cs.countries_quiz;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {
    private static final String DEBUG_TAG = "MainActivity";
    // Position of the result page in the ViewPager2 (it follows the 6 question pages).
    private static final int RESULT_PAGE = ScoreManager.NO_OF_COUNTRIES;
    private static ViewPager2 pager;

    private int currentPosition = 0; // Default to the first page

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d( DEBUG_TAG, "Inside onCreate()" );
        super.onCreate(savedInstanceState);

        // If the app was terminated while it was in the background, the questions of the
        // interrupted quiz are gone. Such a partial quiz is discarded and the app starts over.
        if (savedInstanceState != null && !CountryQuizFragment.isQuizInProgress()) {
            Log.d( DEBUG_TAG, "Partial quiz discarded, going back to the splash screen" );
            startActivity(new Intent(this, SplashScreen.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        pager = findViewById( R.id.viewpager );
        pager.setOrientation(
                ViewPager2.ORIENTATION_HORIZONTAL );

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                if (position == RESULT_PAGE) {
                    int final_score = ScoreManager.getTotalScore();
                    Toast.makeText(MainActivity.this, "Quiz done. Final score is " + final_score, Toast.LENGTH_SHORT).show();

                    // The quiz is over and its result is stored, so the user cannot swipe
                    // back to the questions and change the answers.
                    pager.setUserInputEnabled(false);
                }
            }
        });

        if (savedInstanceState == null) {
            // A new quiz. Any earlier quiz is discarded and the questions of the new quiz are
            // read from the database in an AsyncTask. The pages are shown once they are ready.
            CountryQuizFragment.discardQuiz();
            new QuizQuestionsLoader().execute();
        } else {
            // Below else is executed if a previous app state has been saved (onCreate() is being called after an
            // interrupt occured, for example an orientation change). The quiz in progress is continued.
            // The key = currentFragmentNo is passed to fetch the fragment number the user was on, before the
            // activity was stopped. This fragment number is then used to open the exact fragment the user was on.
            showQuiz();
            int currentPosition = savedInstanceState.getInt("currentFragmentNo", 0);
            Log.d( DEBUG_TAG, "Inside onCreate() AGAIN. Fragment number being restored = " + currentPosition );
            pager.setCurrentItem(currentPosition, false); // Set to the saved position
            if (currentPosition == RESULT_PAGE) {
                pager.setUserInputEnabled(false);
            }
        }
    }

    // Gives the ViewPager2 its adapter, which creates one page per question and the result page.
    private void showQuiz() {
        CountryQuizAdapter avpAdapter = new
                CountryQuizAdapter(
                getSupportFragmentManager(), getLifecycle() );
        pager.setAdapter( avpAdapter );
    }

    // Selects the countries of a new quiz and creates the questions, as a background process,
    // since this reads the continents and neighbours tables.
    private class QuizQuestionsLoader extends AsyncTask<Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            CountryQuizFragment.startNewQuiz(getApplicationContext());
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            Log.d( DEBUG_TAG, "Questions of the new quiz are ready" );
            if (!isFinishing() && !isDestroyed()) {
                showQuiz();
            }
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        Log.d( DEBUG_TAG, "Inside onSaveInstanceState()" );
        // Assuming 'viewPager' is your ViewPager2 instance
        int currentPosition = pager.getCurrentItem();
        outState.putInt("currentFragmentNo", currentPosition);
        Log.d( DEBUG_TAG, "Saving fragment number in Bundle :" + currentPosition );
    }
}
