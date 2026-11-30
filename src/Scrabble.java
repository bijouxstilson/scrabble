import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.util.Random;

//NOTES

//currently have to run this for my characters to show up: 
//[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
//i will figure out how to fix that later or just use normal characters that don't need it
//but i do like the little star so i will endeavor to keep them

public class Scrabble {
    private String[][] board = new String[15][15];

    private ArrayList<Character> tiles = new ArrayList<>(List.<Character>of(
        'A', 'A', 'A', 'A', 'A', 'A', 'A', 'A', 'A', 
        'B', 'B', 'C', 'C', 'D', 'D', 'D', 'D', 
        'E', 'E', 'E', 'E', 'E', 'E', 'E', 'E', 
        'E', 'E', 'E', 'E', 'F', 'F', 'G', 'G', 'G',
        'H', 'H', 'I', 'I', 'I', 'I', 'I', 'I', 'I', 
        'I', 'I', 'J', 'K', 'L', 'L', 'L', 'L', 
        'M', 'M', 'N', 'N', 'N', 'N', 'N', 'N', 
        'O', 'O', 'O', 'O', 'O', 'O', 'O', 'O', 
        'P', 'P', 'Q', 'R', 'R', 'R', 'R', 'R', 'R',
        'S', 'S', 'S', 'S', 'T', 'T', 'T', 'T', 'T',
        'T', 'U', 'U', 'U', 'U', 'V', 'V', 'W', 'W', 
        'X', 'Y', 'Y', 'Z'
    )); 
    
    //above is like that b/c of the very specific scrabble letter amounts. 
    //board w/ letter amounts for ref: 
    //https://i.etsystatic.com/31993984/r/il/b96ecd/5450227924/il_fullxfull.5450227924_2p2z.jpg

    public void play(int players) {
        

        int[] scores = new int[players]; //keeps track of player scores
        char[][] playerTiles = new char[players][7]; //keeps track of player tiles


        Arrays.fill(scores, 0);
        for (int j = 0; j < board.length; j++) {
            Arrays.fill(board[j], " ");
        }

        board[7][7] = "\u2606";

        for (int i = 0; i < players; i++) {
            Arrays.fill(playerTiles[i], '.');
            playerTiles[i] = refillTiles(playerTiles[i]);
        }

        while (!tiles.isEmpty()) {
        
            for (int turn = 0; turn < players; turn++) {
                displayBoard();

                System.out.println("Player " + (turn + 1) + " turn.");

                displayTiles(refillTiles(playerTiles[turn]));
                String coords = ""; 
                char direction = '.';
                String word = "";
                int x = 1;
                int y = 1;
                    
                int count1 = 0;
                int count2 = 0;
            

                do {
                    while (true) {
                        try {
                            if (count1 != 0) {
                                IO.println("That play doesn't work. Please try another word and/or location.\n");
                            }

                            coords = IO.readln("Enter the coordinates for your starting letter (X, Y): ").trim();

                            if (coords.charAt(0) == '(') {
                                coords = coords.substring(1);
                            }

                            if (coords.charAt(coords.length() - 1) == ')') {
                                coords = coords.substring(0, coords.length() - 1);
                            }

                            //IO.println(coords);

                            if (coords.contains(", ")) {
                                x = Integer.parseInt(coords.substring(0, coords.indexOf(",")));
                                y = Integer.parseInt(coords.substring(coords.indexOf(",") + 2));
                            } else if (coords.contains(",")) {
                                x = Integer.parseInt(coords.substring(0, coords.indexOf(",")));
                                y = Integer.parseInt(coords.substring(coords.indexOf(",") + 1));
                            } else {
                                x = Integer.parseInt(coords.substring(0, coords.indexOf(" ")));
                                y = Integer.parseInt(coords.substring(coords.indexOf(" ") + 1));
                            }

                            //IO.println("x: " + x);
                            //IO.println("y: " + y);

                            if (x > 14 || x < 1 || y > 14 || y < 1) {
                                throw new Exception();
                            }

                            x -= 1;
                            y -= 1;

                            direction = IO.readln(
                                "Enter the direction of your word (A for Across |OR| D for Down): ").toUpperCase().charAt(0);
                            if (direction != 'A' && direction != 'D') {
                                throw new Exception();
                            }

                            word = IO.readln("Enter your word: ");
                            break;

                        } catch (Exception e) {
                            IO.println("Try Again.");
                        }
                    }

                    for (char thing : playerTiles[turn]) {
                        IO.print(thing + " ");
                        if (thing == '.') {
                            count1++;
                        }
                    }
                    IO.println();

                
                    //IO.println("REACHED 1");
                    playerTiles[turn] = addWord(playerTiles[turn], x, y, direction, word);

                    for (char thing : playerTiles[turn]) {
                        IO.print(thing + " ");
                        if (thing == '.') {
                            count2++;
                        }
                    }
                    IO.println();

                  /* IO.println("count1: "+  count1);

                    IO.println("count2: "+  count2);
                  */

                } while (count1 == count2);
            }
        }
    }
        

    public char[] refillTiles(char[] playerTiles) {
        Random random = new Random();

        for (int i = 0; i < 7; i++) {
            if (playerTiles[i] == '.') {
                playerTiles[i] = 
                    tiles.remove(random.nextInt(tiles.size())); //removes random letter from tiles + adds it to playerTiles
            }
        }

        return playerTiles;
    }

    //displays the full game board
    public void displayBoard() {
        int sizeDown = 3;
        for (int i = sizeDown; i < board.length-sizeDown; i++) {
            if (i == sizeDown) {
                IO.print("   ");
                for (int k = sizeDown; k < board.length-sizeDown; k++) {
                    if (k < 9) {
                        IO.print("  " + (k+1) + "  ");  //single digits
                    } else {
                        IO.print(" " + (k+1) + "  ");  //double digits
                    }
                    
                }
                IO.println();
               // IO.println("     1    2    3    4    5    ");
            }
            String row1 = "   ";
            String row2 = "";
            if (i < 9) {
                row2 = " " + (i+1) + " ";
            } else {
                row2 = "" + (i+1) + " ";
            }

            for (int j = sizeDown; j < board[0].length-sizeDown; j++) {
                row1 += " ___ ";
                row2 += String.format("|_\u0332%s_|", board[i][j]);
            }
            IO.println(row1);
            IO.println(row2);
        }
    
        /* 
        IO.println("""
             ___
            |‾ ‾|
            |‾ ‾|
            |‾ ‾|
        
        """);*/
 
    }

    /**
     * adds the words to the actual board + rejects them if they don't work
     */
    public char[] addWord(char[] playerTiles, int x, int y, char direction, String word) {

        String [][] boardCopy = new String[15][];
        char[] tilesCopy = playerTiles.clone();

        for (int i = 0; i < board.length; i++) {
            boardCopy[i] = board[i].clone();
        }

        String[] letters = word.toUpperCase().split("");

        int[] checks = new int[7];
        Arrays.fill(checks, -1);


        boolean win = true;

        boolean hasTile = false;

        boolean attached = false;

        if (direction == 'D') {
            for (int i = 0; i < word.length(); i++) {
                hasTile = false;
                if (boardCopy[y + i][x].equals(" ") || boardCopy[y + i][x].equals("\u2606")) {
                   for (int j = 0; j < 7; j++) {
                     if (tilesCopy[j] == letters[i].charAt(0)) {
                        tilesCopy[j] = '.';
                        checks[j] = (y + i);
                        if (boardCopy[y + i][x].equals("\u2606")) {
                            attached = true;
                        }
                        boardCopy[y + i][x] = letters[i];
                        hasTile = true;
                        break;
                     }
                   }
                } else if (boardCopy[y + i][x].equals(letters[i])) {
                    attached = true;
                } else {
                    win = false;
                    break;
                }
                
            }
        } else {
            for (int i = 0; i < word.length(); i++) {
                hasTile = false;
                if (boardCopy[y][x + i].equals(" ") || boardCopy[y][x + i].equals("\u2606")) {
                    for (int j = 0; j < 7; j++) {
                       // IO.println(tilesCopy[j]);
                        if (tilesCopy[j] == letters[i].charAt(0)) {
                            //IO.println("reached");
                            checks[j] = (x + i);
                            tilesCopy[j] = '.';
                            if (boardCopy[y][x + i].equals("\u2606")) {
                                attached = true;
                            }
                            hasTile = true;
                            boardCopy[y][x + i] = letters[i];
                            break;
                        }
                    }
                } else if ((boardCopy[y][x + i].equals(letters[i]))) {
                    attached = true;
                    hasTile = true;
                } else {
                    win = false;
                    break;
                }
                if (!hasTile) {
                    break;
                }
            }
        }

        if (!hasTile) {
            IO.println("You don't have all the tiles needed for that play.");
            return playerTiles;
        }

        if (!attached) {
            if (boardCopy[7][7].equals("\u2606")) {
                IO.println("First tiles must start at or cross the center star.");
            } else {
                IO.println("That word placement isn't attached to the tiles in play.");
            }
            return playerTiles;
        }
        

        if (win) {
            try {


               // win = checkWord(word);

                if (!win) {
                    IO.println("That's not a legal Scrabble word.");
                    return playerTiles;
                }

                
                String check = "";

                if (direction == 'D') {

                    for (int i = 0; i < word.length(); i++) {
                        check = "";
                        if (checks[i] == -1) {
                            continue;
                        }
                        check = boardCopy[checks[i]][x];
                        for (int j = 1; j < 7; j++) {
                            if (!(boardCopy[checks[i]][x - j].equals(" "))) {
                                check = boardCopy[checks[i]][x - j] + check;
                            } else {
                                break;
                            }
                        }

                        for (int j = 1; j < 7; j++) {
                            if (!(boardCopy[checks[i]][x + j].equals(" "))) {
                                check = check + boardCopy[checks[i]][x + j];
                            } else {
                                break;
                            }
                        }

                        IO.println("check1: " + check);

                        /*
                        if (check.length() > 1) {
                            if (checkWord(check) == false) {
                                win = false;
                                IO.println("One or more of the phrases created by that play isn't a legal Scrabble word.");
                                return playerTiles;
                            }
                        }
                            */
                    }
                } else {
                    for (int i = 0; i < word.length(); i++) {
                        check = "";
                        if (checks[i] == -1) {
                            continue;
                        }

                        check = boardCopy[y][checks[i]];

                        for (int j = 1; j < 7; j++) {
                            if (!(boardCopy[y - j][checks[i]].equals(" "))) {
                                check = boardCopy[y - j][checks[i]] + check;
                            } else {
                                break;
                            }
                        }

                        for (int j = 1; j < 7; j++) {
                            if (!(boardCopy[y + j][checks[i]].equals(" "))) {
                                check = check + boardCopy[y + j][checks[i]];
                            } else {
                                break;
                            }
                        }

                        IO.println("check2: " + check);

                       /*if (check.length() > 1) {
                            if (checkWord(check) == false) {
                                win = false;
                                IO.println("One or more of the phrases created by that play isn't a legal Scrabble word.");
                                return playerTiles;
                                //break;
                            }
                        }
                        */
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        if (win) {
            for (int i = 0; i < board.length; i++) {
                board[i] = boardCopy[i].clone();
            }
            playerTiles = tilesCopy.clone();
        }

        //IO.println(playerTiles);

        //IO.println("win: " + win);

        IO.println("checks: ");
        for (int num : checks) {
            IO.print(num + " ");

        }
        IO.println();

        return playerTiles;
        
    }

    public boolean checkWord(String word) throws IOException, NullPointerException, URISyntaxException {
        //GOD HELP ME
        try {
            String url = "https://wordotron.com/api/v1/check-word";

            //{ \"word\": \"HELLO\" }
            URL obj = new URI(url).toURL();

            HttpURLConnection link = (HttpURLConnection) obj.openConnection(); //shoutout geeks4geeks for tutorial on how to do this part !!!

            String data = String.format("{ \"word\": \"%s\" }", word.toUpperCase());

            link.setRequestMethod("POST");
            link.setDoOutput(true);
            link.setRequestProperty("Content-Type", "application/json");

            try (DataOutputStream oos = new DataOutputStream(link.getOutputStream())) { //tried object output stream and it did not work :(
                IO.println("reached");
                oos.write(data.getBytes());
                oos.flush();
            } catch (IOException e) {
                //
            }

            String response = "";

            IO.println(link.getResponseCode());

            if (link.getResponseCode() == HttpURLConnection.HTTP_OK) {  
                try (BufferedReader br = new BufferedReader(new InputStreamReader(link.getInputStream()))) {
                    IO.println("hi");
                    String line = br.readLine();

                    while (line != null) {
                        response = response + line;
                        line = br.readLine();
                    }
                } catch (Exception e) {
                    ///
                }
             }
             
            if (response.contains("true")) {
                return true;
            }
            link.disconnect();
            
        } catch (Exception e) {
            //
        }
        return false;
    
    }

    //displays a player's individual tiles
    public void displayTiles(char[] playerTiles) {

        IO.print(String.format(
            """
             ___   ___   ___   ___   ___   ___   ___
            | %c | | %c | | %c | | %c | | %c | | %c | | %c |
             \u203E\u203E\u203E   \u203E\u203E\u203E   \u203E\u203E\u203E   \u203E\u203E\u203E   \u203E\u203E\u203E   \u203E\u203E\u203E   \u203E\u203E\u203E 
            """
            , playerTiles[0], playerTiles[1], playerTiles[2], playerTiles[3], 
              playerTiles[4], playerTiles[5], playerTiles[6]));
        
      //  IO.println();
        
        //vers with ``` on bottom if overline unicode stops working 
        //again
        //for some reason. whateva 
        /*
        IO.print(String.format(
            """
             ___   ___   ___   ___   ___   ___   ___
            | %c | | %c | | %c | | %c | | %c | | %c | | %c |
             ```   ```   ```   ```   ```   ```   ``` 
            """
            , playerTiles[0], playerTiles[1], playerTiles[2], playerTiles[3], 
              playerTiles[4], playerTiles[5], playerTiles[6]));
      //  }
        IO.println();
        */
    }

    public void main(String[] args) throws Exception{

        int count = 0;

        IO.println("Welcome to Scrabble.\n\n");

        while (count < 2 || count > 4) {
        
            try {
                count = Integer.parseInt(IO.readln("    Enter number of players (2-4): "));

                if (count < 2 || count > 4) {
                    IO.println("Not within accepted range.");
                }
            } catch (Exception e) {
                IO.println("Not a number.");
            } 
        }


        play(count);
    }

}