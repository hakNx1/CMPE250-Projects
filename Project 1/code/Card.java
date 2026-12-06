public class Card {
    int attack; int health;
    int baseAttack; int baseHealth;
    String id; long timeInserted;
    Card(int baseAttack, int baseHealth, String id, long timeInserted){
        this.baseAttack = baseAttack;
        this.baseHealth = baseHealth;
        this.id = id;
        this.timeInserted = timeInserted;
        this.attack = baseAttack; // starts with full
        this.health = baseHealth; // starts with full
    }
    void updateTimeInserted(long timeInserted){
        this.timeInserted = timeInserted;
    }
    void updateBaseHealth(int baseHealth){
        this.baseHealth = baseHealth;
    }
    void updateBaseAttack(int baseAttack){
        this.baseAttack = baseAttack;
    }
    void updateAttack(int attack){
        this.attack = attack;
    }
    void updateHealth(int health){
        this.health = health;
    }
}
