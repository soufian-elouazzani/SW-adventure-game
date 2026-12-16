package model;

import java.util.List;

/**
 * A riddle that blocks an exit until the player answers it.
 * A solved challenge is never played again.
 */
public class Challenge {
    private final String question;
    private final String answer;
    private final List<String> choices;
    private boolean solved;

    public Challenge(String question, String answer, List<String> choices) {
        this.question = question;
        this.answer = answer;
        this.choices = List.copyOf(choices);
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getChoices() {
        return choices;
    }

    public boolean isSolved() {
        return solved;
    }

    /**
     * @return true when the answer is accepted; a correct answer is stored as solved
     */
    public boolean checkAnswer(String given) {
        if (solved) {
            return true;
        }
        if (given != null && answer.equalsIgnoreCase(given.trim())) {
            solved = true;
            return true;
        }
        return false;
    }
}
