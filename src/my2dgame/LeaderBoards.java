
package my2dgame;

public class LeaderBoards {
    String playerId;
    String username;
    int mapId;
    int time;
    int correctAnswer;
    int monsterDefeated;

    public LeaderBoards(String username, int time, int monsterDefeated, int correctAnswer) {
        this.username = username;
        this.time = time;
        this.monsterDefeated = monsterDefeated;
        this.correctAnswer = correctAnswer;
    }
    
    public int getTime() { return time; }
    public int getCorrectAnswer() { return correctAnswer; }
    public int getMonsterDefeated() { return monsterDefeated; }
    public String getUsername() { return username; }
}

