
/**
 * CMPE 250 Project 1 - Nightpass Survivor Card Game
 * 
 * This skeleton provides file I/O infrastructure. Implement your game logic
 * as you wish. There are some import that is suggested to use written below. 
 * You can use them freely and create as manys classes as you want. However, 
 * you cannot import any other java.util packages with data structures, you
 * need to implement them yourself. For other imports, ask through Moodle before 
 * using.
 * 
 * TESTING YOUR SOLUTION:
 * ======================
 * 
 * Use the Python test runner for automated testing:
 * 
 * python test_runner.py              # Test all cases
 * python test_runner.py --type type1 # Test only type1  
 * python test_runner.py --type type2 # Test only type2
 * python test_runner.py --verbose    # Show detailed diffs
 * python test_runner.py --benchmark  # Performance testing (no comparison)
 * 
 * Flags can be combined, e.g.:
 * python test_runner.py -bv              # benchmark + verbose
 * python test_runner.py -bv --type type1 # benchmark + verbose + type1
 * python test_runner.py -b --type type2  # benchmark + type2
 * 
 * MANUAL TESTING (For Individual Runs):
 * ======================================
 * 
 * 1. Compile: cd src/ && javac *.java
 * 2. Run: java Main ../testcase_inputs/test.txt ../output/test.txt
 * 3. Compare output with expected results
 * 
 * PROJECT STRUCTURE:
 * ==================
 * 
 * project_root/
 * ├── src/                     # Your Java files (Main.java, etc.)
 * ├── testcase_inputs/         # Input test files  
 * ├── testcase_outputs/        # Expected output files
 * ├── output/                  # Generated outputs (auto-created)
 * └── test_runner.py           # Automated test runner
 * 
 * REQUIREMENTS:
 * =============
 * - Java SDK 8+ (javac, java commands)
 * - Python 3.6+ (for test runner)
 * 
 * @author CMPE250 Student (replace with your name)
 */

import java.io.*;
import java.util.Scanner;
import java.util.ArrayList;
import java.math.*;
import java.util.StringTokenizer;


public class Main {
    public static void main(String[] args) {
        // Check command line arguments
        if (args.length != 2) {
            System.out.println("Usage: java Main <input_file> <output_file>");
            System.out.println("Example: java Main ../testcase_inputs/test.txt ../output/test.txt");
            return;
        }

        String inFile = args[0];
        String outFile = args[1];

        // Initialize file reader
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(inFile));
        } catch (FileNotFoundException e) {
            System.out.println("Input file not found: " + inFile);
            e.printStackTrace();
            return;
        }

        // Initialize file writer
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(outFile));
        } catch (IOException e) {
            System.out.println("Writing error: " + outFile);
            e.printStackTrace();
            if (reader != null){
                try{
                    reader.close();
                } catch(IOException ignored){}
            }
            return;
        }

        // Process commands line by line
        CardAVL tree = new CardAVL();
        CardSet set = new CardSet();
        DiscardedCards discardedCards = new DiscardedCards();
        int deckCount = 0; int discardCount = 0;
        int survivorPoints = 0; int strangerPoints = 0;
        long time = 0;
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                time++;
                StringTokenizer st = new StringTokenizer(line);
                String command = st.nextToken();

                switch (command) {
                    case "draw_card": {
                        String id = "";
                        int att = 0;
                        int hp = 0;
                        if (st.hasMoreTokens()) id = st.nextToken();
                        if (st.hasMoreTokens()) att = Integer.parseInt(st.nextToken());
                        if (st.hasMoreTokens()) hp = Integer.parseInt(st.nextToken());
                        Card c = new Card(att, hp, id, time);
                        tree.insert(c);
                        writer.write("Added " + id + " to the deck\n");
                        deckCount++; break;
                    }
                    case "battle": {
                        int attack = 0;
                        int health = 0;
                        int hp = 0;
                        if (st.hasMoreTokens()) attack = Integer.parseInt(st.nextToken());
                        if (st.hasMoreTokens()) health = Integer.parseInt(st.nextToken());
                        if (st.hasMoreTokens()) hp = Integer.parseInt(st.nextToken());
                        Card firstPriority = tree.firstSearch(tree.root, attack, health);
                        if(firstPriority != null){
                            writer.write("Found with priority 1, Survivor plays " + firstPriority.id + ", the played card returned to deck, ");
                            tree.delete(firstPriority);
                            firstPriority.updateHealth(firstPriority.health - attack);
                            firstPriority.updateAttack(Math.max(1, (firstPriority.baseAttack * firstPriority.health) / firstPriority.baseHealth));
                            firstPriority.updateTimeInserted(time);
                            tree.insert(firstPriority);
                            survivorPoints += 2;
                            strangerPoints += 1;
                        }
                        else{
                            Card secondPriority = tree.secondSearch(tree.root, attack);
                            if(secondPriority != null){
                                // we survive but do not kill
                                writer.write("Found with priority 2, Survivor plays " + secondPriority.id + ", the played card returned to deck, ");
                                tree.delete(secondPriority);
                                secondPriority.updateHealth(secondPriority.health - attack);
                                secondPriority.updateAttack(Math.max(1, (secondPriority.baseAttack * secondPriority.health) / secondPriority.baseHealth));
                                secondPriority.updateTimeInserted(time);
                                tree.insert(secondPriority);
                                strangerPoints += 1;
                                survivorPoints += 1;
                            }
                            else{
                                // third priority, choose the minimal attacker that kills opponent
                                // we do not survive
                                Card thirdPriority = tree.thirdSearch(tree.root, health);
                                if(thirdPriority != null){
                                    writer.write("Found with priority 3, Survivor plays " + thirdPriority.id + ", the played card is discarded, ");
                                    tree.delete(thirdPriority);
                                    thirdPriority.updateHealth(thirdPriority.baseHealth);
                                    thirdPriority.updateAttack(1);
                                    thirdPriority.updateTimeInserted(time);
                                    discardedCards.addCard(thirdPriority);
                                    deckCount--; discardCount++;
                                    strangerPoints += 2; survivorPoints += 2;
                                    // we do not add it back to the deck
                                }
                                else{
                                    // fourth priority, choose the maximal attacker
                                    Card fourthPriority = tree.fourthSearch(tree.root);
                                    if(fourthPriority != null){
                                        writer.write("Found with priority 4, Survivor plays " + fourthPriority.id + ", the played card is discarded, ");
                                        tree.delete(fourthPriority);
                                        fourthPriority.updateHealth(fourthPriority.baseHealth);
                                        fourthPriority.updateAttack(1);
                                        fourthPriority.updateTimeInserted(time);
                                        discardedCards.addCard(fourthPriority);
                                        deckCount--; discardCount++;
                                        strangerPoints += 2; survivorPoints += 1;
                                    }
                                    else{
                                        writer.write("No card to play, ");
                                        strangerPoints += 2;
                                    }
                                }
                            }
                        }
                        // revival process
                        ArrayList<Card> willRevived = discardedCards.revealProcess(hp, time);
                        for(Card c : willRevived){
                            // writer.write(c.id + " ");
                            c.updateTimeInserted(time);
                            tree.insert(c); // add back to the deck
                            time++;
                        }
                        discardCount -= willRevived.size(); deckCount += willRevived.size();
                        writer.write(willRevived.size() + " cards revived\n");
                        break;
                    }
                    case "find_winning": {
                        if(survivorPoints >= strangerPoints){
                            writer.write("The Survivor, Score: " + survivorPoints + "\n");
                        }
                        else{
                            writer.write("The Stranger, Score: " + strangerPoints + "\n");
                        }
                        break;
                    }
                    case "deck_count": {
                        writer.write("Number of cards in the deck: " + deckCount + "\n");
                        break;
                    }


                    case "discard_pile_count": {
                        writer.write("Number of cards in the discard pile: " + discardCount + "\n");
                        break;
                    }

                    case "steal_card": {
                        int attack = 0;
                        int health = 0;
                        if (st.hasMoreTokens()) attack = Integer.parseInt(st.nextToken());
                        if (st.hasMoreTokens()) health = Integer.parseInt(st.nextToken());
                        Card stolen = tree.firstSearch(tree.root, health, attack + 1);
                        if(stolen != null){
                            tree.delete(stolen);
                            writer.write("The Stranger stole the card: " + stolen.id + "\n");
                            deckCount--;
                        }
                        else{
                            writer.write("No card to steal\n");
                        }
                        break;
                    }
                    default: {
                        System.out.println("Invalid command: " + command);
                        // scanner.close();
                        writer.close();
                        reader.close();
                        return;
                    }
                }

            }

        } catch (Exception e) {
            System.out.println("Error processing commands: " + e.getMessage());
            e.printStackTrace();
        }

        // Clean up resources
        try {
            writer.close();
        } catch (IOException e2) {
            System.out.println("Writing error");
            e2.printStackTrace();
        }

        if (reader != null) {
            try{
                reader.close();
            } catch(IOException ignored){}
        }

        // System.out.println("end");
        return;
    }
}
