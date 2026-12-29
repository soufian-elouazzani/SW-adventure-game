package model;

import java.text.Normalizer;
import java.util.Locale;

/**
 * A riddle that blocks an exit until the player answers it.
 * A solved challenge is never played again.
 */
public class Challenge {
    private final String question;
    private final String answer;
    private boolean solved;

    public Challenge(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() {
        return question;
    }

    public boolean isSolved() {
        return solved;
    }

    /**
     * Case, accents and a leading French article are ignored: "L'Homme" equals "homme".
     *
     * @return true when the answer is accepted; a correct answer is stored as solved
     */
    public boolean checkAnswer(String answer) {
        if (!solved && answer != null) {
            solved = simplify(this.answer).equals(simplify(answer));
        }
        return solved;
    }

    private static String simplify(String text) {
        return Normalizer.normalize(text.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceFirst("^(le |la |l['’]|un |une )", "")
                .trim();
    }
}
