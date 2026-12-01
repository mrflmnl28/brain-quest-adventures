package restoration;

import Questions.QnASystem;
import Questions.Question;
import crafting.CraftingSystem;
import entity.Entity;
import entity.Player;
import fishing.FishDefinition;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import my2dgame.Gamepanel;
import objectclass.objCopperBar;
import objectclass.objDewberrySeeds;
import objectclass.objGeode;
import objectclass.objGoldenMelonSeeds;
import objectclass.objMoistureGel;
import objectclass.objQualitySoil;
import objectclass.objSunturnip;
import objectclass.objSunturnipSeeds;
import objectclass.objSwiftMulch;
import objectclass.objTimber;

/**
 * Strictly Optional Town Noticeboard: Weekly Special Orders + Optional Scholar Quiz Challenges
 * (powered by existing Questions.QnASystem, awarding one-time bonus seeds, fertilizers, geodes, and coins).
 */
public class NoticeboardSystem {
    public static final class SpecialOrder {
        public final String id;
        public final String title;
        public final String description;
        public final String requiredItem; // or "ANY_FISH"
        public final int requiredQty;
        public final int rewardCoins;
        public final String rewardItemName;
        public final int rewardItemQty;

        public SpecialOrder(String id, String title, String description,
                            String requiredItem, int requiredQty,
                            int rewardCoins, String rewardItemName, int rewardItemQty) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.requiredItem = requiredItem;
            this.requiredQty = requiredQty;
            this.rewardCoins = rewardCoins;
            this.rewardItemName = rewardItemName;
            this.rewardItemQty = rewardItemQty;
        }
    }

    public static final class QuizChallenge {
        public final String id;
        public final String title;
        public final int qnaMapTopic;
        public final int rewardCoins;
        public final String rewardItemName;
        public final int rewardItemQty;

        public QuizChallenge(String id, String title, int qnaMapTopic,
                             int rewardCoins, String rewardItemName, int rewardItemQty) {
            this.id = id;
            this.title = title;
            this.qnaMapTopic = qnaMapTopic;
            this.rewardCoins = rewardCoins;
            this.rewardItemName = rewardItemName;
            this.rewardItemQty = rewardItemQty;
        }
    }

    private final Gamepanel gp;
    private final List<SpecialOrder> orders = new ArrayList<>();
    private final List<QuizChallenge> quizzes = new ArrayList<>();
    public final Set<String> completedOrderIds = new HashSet<>();
    public final Set<String> completedQuizIds = new HashSet<>();

    // Active optional quiz state inside noticeboard UI
    public QuizChallenge activeQuiz = null;
    public Question activeQuestion = null;
    public int quizChoiceCursor = 0;

    public NoticeboardSystem(Gamepanel gp) {
        this.gp = gp;
        registerDefaults();
    }

    private void registerDefaults() {
        orders.clear();
        quizzes.clear();

        orders.add(new SpecialOrder(
                "order_timber", "Bridge Builder's Timber Order",
                "Deliver 8 Timber to support island repairs.",
                objTimber.objName, 8, 150, objQualitySoil.objName, 3));
        orders.add(new SpecialOrder(
                "order_harvest", "Town Pantry Fresh Harvest",
                "Deliver 2 Sunturnips of any quality.",
                objSunturnip.objName, 2, 200, objDewberrySeeds.objName, 3));
        orders.add(new SpecialOrder(
                "order_angler", "Pier Angler's Catch",
                "Deliver any 2 freshly caught Fish.",
                "ANY_FISH", 2, 220, objGoldenMelonSeeds.objName, 2));
        orders.add(new SpecialOrder(
                "order_foundry", "Blacksmith's Smelting Quota",
                "Deliver 2 smelted Copper Bars.",
                objCopperBar.objName, 2, 300, objGeode.objName, 2));

        quizzes.add(new QuizChallenge(
                "quiz_town", "Hometown Heritage Challenge", 0,
                120, objSunturnipSeeds.objName, 3));
        quizzes.add(new QuizChallenge(
                "quiz_hub", "Island History Challenge", 2,
                150, objSwiftMulch.objName, 3));
        quizzes.add(new QuizChallenge(
                "quiz_forest", "Forest Archives Challenge", 6,
                180, objMoistureGel.objName, 3));
        quizzes.add(new QuizChallenge(
                "quiz_master", "Scholar's Applied Math Bonus", 0,
                250, objGeode.objName, 2));
    }

    public void reset() {
        completedOrderIds.clear();
        completedQuizIds.clear();
        activeQuiz = null;
        activeQuestion = null;
        quizChoiceCursor = 0;
    }

    public List<SpecialOrder> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public List<QuizChallenge> getQuizzes() {
        return Collections.unmodifiableList(quizzes);
    }

    public boolean isOrderCompleted(String id) {
        return completedOrderIds.contains(id);
    }

    public boolean isQuizCompleted(String id) {
        return completedQuizIds.contains(id);
    }

    public boolean canCompleteOrder(Player player, SpecialOrder order) {
        if (player == null || order == null || isOrderCompleted(order.id)) return false;
        if ("ANY_FISH".equals(order.requiredItem)) {
            return countAnyFish(player) >= order.requiredQty;
        }
        return CraftingSystem.countMatching(player, order.requiredItem) >= order.requiredQty;
    }

    /** Completes a Weekly Special Order exactly once and awards bonus coins + items. */
    public boolean completeOrder(Player player, SpecialOrder order) {
        if (order == null || isOrderCompleted(order.id)) {
            gp.ui.addMessage("Order already completed!", new Color(210, 210, 220));
            return false;
        }
        if (!canCompleteOrder(player, order)) {
            gp.ui.addMessage("Need " + order.requiredQty + "x " + order.requiredItem + " to complete order.",
                    new Color(255, 186, 108));
            return false;
        }
        if ("ANY_FISH".equals(order.requiredItem)) {
            consumeAnyFish(player, order.requiredQty);
        } else {
            CraftingSystem.consumeMatching(player, order.requiredItem, order.requiredQty);
        }
        completedOrderIds.add(order.id);
        grantBonus(player, order.rewardCoins, order.rewardItemName, order.rewardItemQty, order.title);
        return true;
    }

    /** Starts an optional QnA quiz challenge from the Town Noticeboard. */
    public Question startQuiz(QuizChallenge quiz) {
        if (quiz == null || isQuizCompleted(quiz.id)) {
            gp.ui.addMessage("You already claimed this Noticeboard Challenge!", new Color(210, 210, 220));
            return null;
        }
        activeQuiz = quiz;
        quizChoiceCursor = 0;
        if ("quiz_master".equals(quiz.id)) {
            activeQuestion = new Question(
                    "If a Preserve Jar turns a 45g Sunturnip into 2x + 50g Pickles, what does 1 jar sell for?",
                    new String[]{"95g", "140g", "190g"},
                    1);
        } else {
            QnASystem qna = new QnASystem(quiz.qnaMapTopic);
            activeQuestion = qna.getRandomQuestion();
        }
        return activeQuestion;
    }

    /** Submits an answer to the active optional Noticeboard quiz (zero penalty on wrong, one-time bonus on correct). */
    public boolean submitQuizAnswer(Player player, int selectedIdx) {
        if (activeQuiz == null || activeQuestion == null) return false;
        if (isQuizCompleted(activeQuiz.id)) {
            activeQuiz = null;
            activeQuestion = null;
            return false;
        }
        if (selectedIdx == activeQuestion.correctAnswerIndex) {
            QuizChallenge done = activeQuiz;
            completedQuizIds.add(done.id);
            activeQuiz = null;
            activeQuestion = null;
            grantBonus(player, done.rewardCoins, done.rewardItemName, done.rewardItemQty, done.title);
            return true;
        } else {
            gp.ui.addMessage("Not quite! Feel free to try again — zero penalty on Noticeboard quizzes.",
                    new Color(255, 196, 112));
            return false;
        }
    }

    private void grantBonus(Player player, int coins, String itemName, int qty, String label) {
        player.coin += coins;
        Entity reward = gp.eGenerator.getObject(itemName);
        if (reward != null) {
            reward.amount = reward.stackable ? qty : 1;
            player.canObtainItem(reward);
        }
        player.fieldJournal.recordNoticeboardCompleted();
        gp.playSE(14);
        gp.ui.addMessage(label + " complete! +" + coins + "g & " + itemName + " x" + qty,
                new Color(255, 224, 86));
    }

    private int countAnyFish(Player player) {
        int total = 0;
        for (Entity e : player.inventory) {
            if (e != null && FishDefinition.isFishName(e.name)) {
                total += e.stackable ? Math.max(1, e.amount) : 1;
            }
        }
        return total;
    }

    private void consumeAnyFish(Player player, int qty) {
        int rem = qty;
        for (int i = 0; i < player.inventory.size() && rem > 0; i++) {
            Entity e = player.inventory.get(i);
            if (e != null && FishDefinition.isFishName(e.name)) {
                int take = Math.min(Math.max(1, e.amount), rem);
                e.amount -= take;
                rem -= take;
                if (e.amount <= 0) {
                    player.inventory.remove(i);
                    i--;
                }
            }
        }
    }

    public String serialize() {
        return String.join(",", completedOrderIds) + "|" + String.join(",", completedQuizIds);
    }

    public void deserialize(String data) {
        reset();
        if (data == null || data.isBlank()) return;
        String[] parts = data.split("\\|", -1);
        if (parts.length > 0 && !parts[0].isBlank()) {
            for (String id : parts[0].split(",")) {
                if (!id.isBlank()) completedOrderIds.add(id.trim());
            }
        }
        if (parts.length > 1 && !parts[1].isBlank()) {
            for (String id : parts[1].split(",")) {
                if (!id.isBlank()) completedQuizIds.add(id.trim());
            }
        }
    }
}
