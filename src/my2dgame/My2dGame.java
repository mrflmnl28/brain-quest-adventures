
package my2dgame;

import javax.swing.JFrame;

public class My2dGame {

    public static JFrame window;
    public static void main(String[] args) {
        CrashLog.install();
        window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("Brain Quest Adventures");
        
        Gamepanel panel = new Gamepanel();
        CrashLog.setContext(panel);
       
        panel.Config.loadConfig();
        if(panel.fullScreen == true){
            window.setUndecorated(true);
        }
        window.add(panel);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        
        panel.setupgame();
        panel.startGameThread();
    }
    
}
