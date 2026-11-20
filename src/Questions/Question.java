
package Questions;


public class Question {
   public String questionText;
   public String[] choices;
   public int correctAnswerIndex;

    public Question(String questionText, String[] choices, int correctAnswerIndex) {
        this.questionText = questionText;
        this.choices = choices;
        this.correctAnswerIndex = correctAnswerIndex;
    }
}

