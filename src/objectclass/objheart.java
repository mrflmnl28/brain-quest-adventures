package objectclass;
import entity.Entity;
import my2dgame.Gamepanel;
public class objheart extends Entity{
    public static final String objName = "heart";
    public objheart(Gamepanel gp){
        super(gp);
        name = objName;
        //(modified by warren)
        image = setup("objects/empty_1" ,48 ,48);
        image2 = setup("objects/empty_2" ,48 ,48);
        image3 = setup("objects/empty_3" ,48 ,48);
        image4 = setup("objects/red_1" ,48 ,48);
        image5 = setup("objects/red_2" ,48 ,48);
        image6 = setup("objects/red_3" ,48 ,48);
        image7 = setup("objects/red_4" ,48 ,48);
    }
}
