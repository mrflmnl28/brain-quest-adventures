package objectclass;
import entity.Entity;
import my2dgame.Gamepanel;

public class objkey extends Entity{
    Gamepanel gp;
    public static final String objName = "key";
    public objkey(Gamepanel gp){
        super(gp);
        this.gp = gp;
        type = type_consumable;
        name = objName;      
        down1 = setup("objects/key" , gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{" + name + "}\n An old Key";
        price = 10;
        stackable = true;
    }
    public boolean use(Entity entity){
        gp.gameState = gp.dialoguestate;
        
        int objIndex = getDetected(entity, gp.obj, "door");
        
        System.out.println(objIndex);
        if(objIndex != 999){
            gp.ui.currentdialogue = "Are you trying to eat the " + name + "?!\nYou donkey!";
            gp.obj[gp.currentMap][objIndex] = null;
            return true;
        }else{
            
            gp.ui.currentdialogue = "What are you doing?";
            return false;
        }
    }
}
