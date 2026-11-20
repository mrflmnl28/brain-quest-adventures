
package my2dgame;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class config {
    Gamepanel gp;
    
    public config(Gamepanel gp){
        this.gp = gp;
    }
    
    public void saveConfig(){
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter("config.txt"));
            
            //fullscreensave
            if(gp.fullScreen == true){
                bw.write("On");
            }if(gp.fullScreen == false){
                bw.write("Off");
            }
            
            bw.newLine();
            
            //music vol
            bw.write(String.valueOf(gp.music.volumeScale));
            bw.newLine();
            
            //se vol
            bw.write(String.valueOf(gp.se.volumeScale));
            bw.newLine();
            
            bw.close();
        } catch (IOException ex) {
            Logger.getLogger(config.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void loadConfig(){
        try {
            BufferedReader br = new BufferedReader(new FileReader("config.txt"));
            
            String s = br.readLine();
            
            //full screen check
            if(s.equals("On")){
                gp.fullScreen = true;
            }
            if(s.equals("Off")){
                gp.fullScreen = false;
            }
             
            // music volume read
            s = br.readLine();
            gp.music.volumeScale = Integer.parseInt(s);
            
            s = br.readLine();
            gp.se.volumeScale = Integer.parseInt(s);
            
            br.close();
            
        } catch (Exception ex) {
            Logger.getLogger(config.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
