import java.util.ArrayList;

public class DiscardedCards {
    CardSet discardedDeck;
    DiscardedCards() {
        discardedDeck = new CardSet();
    }
    public void addCard(Card card){
        discardedDeck.insert(card);
    }
    public void removeCard(Card card){
        discardedDeck.delete(card);
    }
    public ArrayList<Card> revealProcess(int healPoolPoints, long time) {
        long curTime = time;
        ArrayList<Card> toRevive = new ArrayList<>();

        while (healPoolPoints > 0) {
            // priority 1: find the largest card <= healPoolPoints
            Card c = discardedDeck.findLastLE(healPoolPoints);

            if (c != null) {
                discardedDeck.delete(c);

                // fully heal the card
                healPoolPoints -= c.health;
                c.updateHealth(c.baseHealth);

                // update base attack
                c.updateBaseAttack(c.baseAttack * 90 / 100);
                c.updateAttack(Math.max(1, c.baseAttack));

                // update time
                c.updateTimeInserted(curTime);

                toRevive.add(c);
                curTime++;
            } else {
                // priority 2: partially heal the smallest card >= healPoolPoints
                Card d = discardedDeck.findFirstGE(healPoolPoints);
                if (d == null) break;

                discardedDeck.delete(d);

                // partially heal
                d.updateHealth(d.health - healPoolPoints);

                // update base attack
                d.updateBaseAttack(d.baseAttack * 95 / 100);
                d.updateAttack(Math.max(1, d.baseAttack));

                // update time
                d.updateTimeInserted(curTime);
                discardedDeck.insert(d);  // add it back

                break;
            }
        }
        return toRevive;
    }
}
