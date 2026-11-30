import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
                String coords; 
                char direction;
                String word;
                int x;
                int y;

                while (true) {
                    try {
                        coords = IO.readln("Enter the coordinates for your starting letter (X, Y): ").trim();

                        if (coords.charAt(0) == '(') {
                            coords = coords.substring(1);
                        }

                        if (coords.charAt(coords.length() - 1) == ')') {
                            coords = coords.substring(0, coords.length() - 1);
                        }

                      //  IO.println(coords);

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

                x -= 1;
                y -= 1;

                addWord(playerTiles[turn], x, y, direction, word);

            }
            break;
        }

        displayBoard();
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

    public char[] addWord(char[] playerTiles, int x, int y, char direction, String word) {
        //
        //String[][] boardCopy = new String[15][];

        String [][] boardCopy = new String[15][];

        for (int i = 0; i < board.length; i++) {
            boardCopy[i] = board[i].clone();
        }

        String[] letters = word.toUpperCase().split("");

        //check if word is legal at some point

        boolean win = true;

        if (direction == 'D') {
            for (int i = 0; i < word.length(); i++) {
                if (boardCopy[y + i][x].equals(" ") || boardCopy[y + i][x].equals("\u2606")) {
                   for (int j = 0; j < 7; j++) {
                     if (playerTiles[j] == letters[i].charAt(0)) {
                        playerTiles[j] = '.';
                        boardCopy[y + i][x] = letters[i];
                     }
                   }
                } else if (!(boardCopy[y + i][x].equals(letters[i]))) {
                    win = false;
                    break;
                }
            }
        } else {

        }
        
        if (win) {
            for (int i = 0; i < board.length; i++) {
                board[i] = boardCopy[i].clone();
            }
        }

        return playerTiles;
        
    }

    public boolean checkWord(String word) {
        //GOD HELP ME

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