package my2dgame;
import entity.Entity;
import tiles.Tiles;

public class CollisionCheck {
    Gamepanel gp;
    
    public CollisionCheck(Gamepanel gp){
        this.gp = gp;
    }

    /** Tile lookup that is safe at every map edge. */
    private int tileIdAt(int col, int row) {
        int maxCol = gp.maxWorldCol;
        int maxRow = gp.maxWorldRow;
        if (col < 0) {
            col = 0;
        } else if (col >= maxCol) {
            col = maxCol - 1;
        }
        if (row < 0) {
            row = 0;
        } else if (row >= maxRow) {
            row = maxRow - 1;
        }
        return gp.tileM.mapTileNum[gp.currentMap][col][row];
    }

    private boolean isSolid(int tileId) {
        Tiles[] tiles = gp.tileM.tile;
        if (tiles == null || tileId < 0 || tileId >= tiles.length) {
            return false;
        }
        Tiles tile = tiles[tileId];
        return tile != null && tile.collision;
    }

    private boolean solidAt(int col, int row) {
        return isSolid(tileIdAt(col, row));
    }

    public void checkTile(Entity entity){
        int entityleftworldX = (int)entity.worldx + entity.solidArea.x;
        int entityrightworldX = (int)entity.worldx + entity.solidArea.x + entity.solidArea.width;
        int entitytopworldY = (int)entity.worldy + entity.solidArea.y;
        int entitybottomworldY = (int)entity.worldy + entity.solidArea.y + entity.solidArea.height;

        int entityleftcol = entityleftworldX / gp.PlayerTileSize;
        int entityrightcol = entityrightworldX / gp.PlayerTileSize;
        int entitytoprow = entitytopworldY / gp.PlayerTileSize;
        int entitybottomrow = entitybottomworldY / gp.PlayerTileSize;

        switch(entity.direction){
            case "up":
                entitytoprow = (entitytopworldY - entity.speed) / gp.PlayerTileSize;
                int middleUpX = (entityleftworldX + entityrightworldX) / 2;
                int middleUpCol = middleUpX / gp.PlayerTileSize;

                if(solidAt(entityleftcol, entitytoprow)
                        || solidAt(entityrightcol, entitytoprow)
                        || solidAt(middleUpCol, entitytoprow)){
                    entity.collision = true;
                }
                break;

            case "down":
                entitybottomrow = (entitybottomworldY + entity.speed) / gp.PlayerTileSize;
                int middleDownX = (entityleftworldX + entityrightworldX) / 2;
                int middleDownCol = middleDownX / gp.PlayerTileSize;

                if(solidAt(entityleftcol, entitybottomrow)
                        || solidAt(entityrightcol, entitybottomrow)
                        || solidAt(middleDownCol, entitybottomrow)){
                    entity.collision = true;
                }
                break;

            case "left":
                entityleftcol = (entityleftworldX - entity.speed) / gp.PlayerTileSize;
                int middleLeftY = (entitytopworldY + entitybottomworldY) / 2;
                int middleLeftRow = middleLeftY / gp.PlayerTileSize;

                if(solidAt(entityleftcol, entitytoprow)
                        || solidAt(entityleftcol, entitybottomrow)
                        || solidAt(entityleftcol, middleLeftRow)){
                    entity.collision = true;
                }
                break;

            case "right":
                entityrightcol = (entityrightworldX + entity.speed) / gp.PlayerTileSize;
                int middleRightY = (entitytopworldY + entitybottomworldY) / 2;
                int middleRightRow = middleRightY / gp.PlayerTileSize;

                if(solidAt(entityrightcol, entitytoprow)
                        || solidAt(entityrightcol, entitybottomrow)
                        || solidAt(entityrightcol, middleRightRow)){
                    entity.collision = true;
                }
                break;
        }
    }
      
    public int checKoBJECT(Entity entity, boolean player){
        int index = 999;
        
        for(int i = 0; i< gp.obj[1].length; i++){
            if(gp.obj[gp.currentMap][i] != null){
                // get entity solid area position    
                entity.solidArea.x = (int)entity.worldx +  entity.solidArea.x;
                entity.solidArea.y = (int)entity.worldy +  entity.solidArea.y;
                
                // to get the object solid area position
                gp.obj[gp.currentMap][i].solidArea.x = (int)gp.obj[gp.currentMap][i].worldx + gp.obj[gp.currentMap][i].solidArea.x;
                gp.obj[gp.currentMap][i].solidArea.y = (int)gp.obj[gp.currentMap][i].worldy + gp.obj[gp.currentMap][i].solidArea.y;
                
                switch(entity.direction){
                    case "up":
                        entity.solidArea.y -= entity.speed;
                        break;
                    case "down":
                        entity.solidArea.y += entity.speed;
                        break;
                    case "left":
                        entity.solidArea.x -= entity.speed;
                        break;
                    case "right":
                        entity.solidArea.x += entity.speed;
                    break;
                }
                if(entity.solidArea.intersects(gp.obj[gp.currentMap][i].solidArea)){
                    if(gp.obj[gp.currentMap][i].collision == true){
                        entity.collision = true;
                    }
                    if(player == true){
                        index = i;
                    }
                }
                entity.solidArea.x = entity.solidAreax;
                entity.solidArea.y = entity.solidAreay;
                gp.obj[gp.currentMap][i].solidArea.x = gp.obj[gp.currentMap][i].solidAreaDefaultX;
                gp.obj[gp.currentMap][i].solidArea.y = gp.obj[gp.currentMap][i].solidAreaDefaultY;
            }
        }
        return index;
    }
    
    //check npc collision
    public int checkEntity(Entity entity, Entity[][] target){
        int index = 999;
        
        for(int i = 0; i< target[1].length; i++){       
            if(target[gp.currentMap][i] != null){
                // get entity solid area position    
                entity.solidArea.x = (int)entity.worldx +  entity.solidArea.x;
                entity.solidArea.y = (int)entity.worldy +  entity.solidArea.y;
                
                // to get the object solid area position
                target[gp.currentMap][i].solidArea.x = (int)target[gp.currentMap][i].worldx + target[gp.currentMap][i].solidArea.x;
                target[gp.currentMap][i].solidArea.y = (int)target[gp.currentMap][i].worldy + target[gp.currentMap][i].solidArea.y;
                
                switch(entity.direction){
                    case "up":
                        entity.solidArea.y -= entity.speed;
                        break;
                    case "down":
                        entity.solidArea.y += entity.speed;
                        break;
                    case "left":
                        entity.solidArea.x -= entity.speed;
                        break;
                    case "right":
                        entity.solidArea.x += entity.speed;
                        break;
                }
                if(entity.solidArea.intersects(target[gp.currentMap][i].solidArea)){ 
                    if(target[gp.currentMap][i] != entity){
                        entity.collision = true;
                        index = i;
                    }
                }
                entity.solidArea.x = entity.solidAreax;
                entity.solidArea.y = entity.solidAreay;
                target[gp.currentMap][i].solidArea.x = target[gp.currentMap][i].solidAreax;
                target[gp.currentMap][i].solidArea.y = target[gp.currentMap][i].solidAreay;
            }
        }
        return index;
    }
    
    // In CollisionCheck.java
    public boolean checkPlayer(Entity entity){
        boolean contactPlayer = false;

        // Only proceed with collision check if player is not in cooldown
        if (!gp.player.collisionCooldown) {
            // get entity solid area position    
            entity.solidArea.x = (int)entity.worldx + entity.solidArea.x;
            entity.solidArea.y = (int)entity.worldy + entity.solidArea.y;

            // to get the object solid area position
            gp.player.solidArea.x = (int)gp.player.worldx + gp.player.solidArea.x;
            gp.player.solidArea.y = (int)gp.player.worldy + gp.player.solidArea.y;

            switch(entity.direction){
                case "up":
                    entity.solidArea.y -= entity.speed;        
                    break;
                case "down":
                    entity.solidArea.y += entity.speed;
                    break;
                case "left":
                    entity.solidArea.x -= entity.speed;
                    break;
                case "right":
                    entity.solidArea.x += entity.speed;
                    break;
            }

            if(entity.solidArea.intersects(gp.player.solidArea)){   
                entity.collision = true;
                contactPlayer = true;

                // Check if entity is a monster (by checking if it exists in the monster array)
                boolean isMonster = false;
                for (int i = 0; i < gp.monster[1].length; i++) {
                    if (gp.monster[gp.currentMap][i] == entity) {
                        isMonster = true;
                        gp.gameState = gp.qnaState;
                        gp.ui.openQnA(gp.monster[gp.currentMap][i]);
                        System.out.println("Current Monster: " + entity);
                        gp.player.collisionCooldown = true;
                        gp.player.collisionCooldownCounter = 0;
                        break;
                    }
                }
            }
        }

        // Reset positions regardless of cooldown state
        entity.solidArea.x = entity.solidAreax;
        entity.solidArea.y = entity.solidAreay;
        gp.player.solidArea.x = gp.player.solidAreax;
        gp.player.solidArea.y = gp.player.solidAreay;

        return contactPlayer;
    }
}
