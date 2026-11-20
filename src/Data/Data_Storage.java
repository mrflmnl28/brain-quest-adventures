package Data;
import java.io.Serializable;
import java.util.ArrayList;

public class Data_Storage implements Serializable{
    //playerstats
    int level;
    int maxlife;
    int life;
    int strength;
    int dexterity;
    int exp;
    int nextlvlexp;
    int coin;
    
    //
    ArrayList<String>itemNames = new ArrayList<>();
    ArrayList<Integer>itemAmounts = new ArrayList<>();
    
    int currentWeaponSlot;
    int currentShieldSlot;
}
