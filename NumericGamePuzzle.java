package com.sliddingpuzzle;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.Box;
import javax.swing.Timer;

public class NumericGamePuzzle extends Frame implements ActionListener {
	private static final long serialVersionUID=1L;
	private Button[] buttons=new Button[9];
    private int emptyIndex=8; 
    private ArrayList<Integer> numbers=new ArrayList<>();
    private ArrayList<Integer> previousState=new ArrayList<>();
    private Button resetButton, restartButton;
    private int stepCount=0; 
    private static String resourcePath="best_score.txt";
   InputStream inputStream=NumericGamePuzzle.class.getClassLoader().getResourceAsStream("best_score.txt");
   private int bestScore=Integer.MAX_VALUE;
    
    private int incstepCount=0; 
    private int elapsedTime=0; 
    private Timer timer;         
    private boolean isPaused=false;

    private Label stepLabel;
    private Label timerLabel;
    private static String message1;
    private Button pauseResumeButton;

    public NumericGamePuzzle() {
    	
    	 setTitle("Numeric Puzzle Game");
    	 setSize(700, 600); 
    	 setLayout(new BorderLayout());
    	 startTimer(); 
    	 centerWindow();
    	 setVisible(true);
    	
        setTitle("3x3 Numeric Puzzle Game");
        setSize(500, 650);
        setLayout(new BorderLayout());
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
        
        initializeHeader();
        loadBestScore();

        for (int i=1;i<=8;i++) {
            numbers.add(i);
        }
        numbers.add(0); 
        shuffleNumbers();
        initializeFooter();
        setVisible(true);
        showBestScore();
        centerWindow();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Button clickedButton=(Button) e.getSource();
        int clickedIndex=findButtonIndex(clickedButton);

        if (clickedIndex==-1) {
            System.out.println("Error: Clicked button not found in array.");
            return;
        }
        savePreviousState();
        if (isAdjacent(clickedIndex, emptyIndex)) {
            swapButtons(clickedIndex, emptyIndex);
            emptyIndex = clickedIndex;
            incrementStepCount();
            stepCount++; 
            if (isSolved()) {
                handleGameCompletion();
            }
        }
    }

    private int findButtonIndex(Button button) {
        for (int i=0;i<buttons.length;i++) {
            if (buttons[i]==button) {
                return i;
            }
        }
        return -1;
    }
    
    
    private void centerWindow() {
        Dimension screenSize=Toolkit.getDefaultToolkit().getScreenSize();
        int x=(screenSize.width - getWidth())/2;
        int y=(screenSize.height - getHeight())/2;
        setLocation(x, y);
    }
    
    private static void centerDialog(Dialog dialog) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x=(screenSize.width - dialog.getWidth()) / 2;
        int y=(screenSize.height - dialog.getHeight()) / 2;
        dialog.setLocation(x, y);
    }
    
    private void initializeHeader() {
        Panel outerHeaderPanel=new Panel(new BorderLayout());
        outerHeaderPanel.add(Box.createVerticalStrut(20), BorderLayout.NORTH); 
        Panel headerPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 20, 12)); 
        headerPanel.setPreferredSize(new Dimension(getWidth(), 50)); 
        headerPanel.setBackground(Color.LIGHT_GRAY); 

        stepLabel=new Label("Steps:  0    ");
        stepLabel.setFont(new Font("Arial", Font.BOLD, 14));
        timerLabel=new Label("Time: 0s     ");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        Label emptyLabel=new Label("");
        Label emptyLabel2=new Label("");

        pauseResumeButton=new Button("  Pause  ");
        pauseResumeButton.setFont(new Font("Arial", Font.BOLD, 14));
        pauseResumeButton.setBackground(new Color(173, 216, 230));
        add(pauseResumeButton, BorderLayout.CENTER);
        pauseResumeButton.addActionListener(e -> togglePauseResume());

        headerPanel.add(stepLabel);
        headerPanel.add(emptyLabel);
        headerPanel.add(timerLabel);
        headerPanel.add(emptyLabel2);
        headerPanel.add(pauseResumeButton);

        outerHeaderPanel.add(headerPanel, BorderLayout.CENTER);
        add(outerHeaderPanel, BorderLayout.NORTH);
        Panel panel=new Panel(new BorderLayout());
 	    panel.add(Box.createVerticalStrut(20), BorderLayout.SOUTH); 
 	    panel.add(headerPanel, BorderLayout.CENTER);
        add(panel, BorderLayout.NORTH);
        
    }
    
    private void initializeFooter() {
    	initializeGameWithSpaces();
        Panel footerPanel=new Panel(new FlowLayout(FlowLayout.CENTER, 20, 14)); 
        footerPanel.setPreferredSize(new Dimension(getWidth(), 60)); 
        footerPanel.setBackground(Color.LIGHT_GRAY);

        resetButton=new Button("Reset");
        resetButton.setFont(new Font("Arial", Font.BOLD, 16));
        resetButton.setBackground(new Color(173, 216, 230));
        resetButton.addActionListener(e -> resetGame());

        restartButton=new Button("Restart");
        restartButton.setFont(new Font("Arial", Font.BOLD, 16));
        restartButton.setBackground(new Color(173, 216, 230));
        restartButton.addActionListener(e -> restartGame());

        footerPanel.add(resetButton);
        footerPanel.add(restartButton);

        add(footerPanel, BorderLayout.SOUTH); 
    }

    private void initializeGameWithSpaces() {
        Panel outerPanel=new Panel(new BorderLayout(10,0));
        Panel gamePanel=new Panel(new GridLayout(3, 3));
     
     for (int i=0;i<9;i++) {
         buttons[i]=new Button(numbers.get(i)==0 ? "" : String.valueOf(numbers.get(i)));
         buttons[i].setFont(new Font("Arial", Font.BOLD, 20));
         buttons[i].setPreferredSize(new Dimension(5, 5)); 
         buttons[i].addActionListener(this);
         gamePanel.add(buttons[i]);

         if (numbers.get(i)==0) {
             emptyIndex=i;
             buttons[i].setBackground(Color.GRAY);
         }
         else {
        	  buttons[i].setBackground(Color.BLUE);
              buttons[i].setForeground(Color.WHITE); 
         }
     }
     add(gamePanel, BorderLayout.CENTER);
     outerPanel.add(gamePanel, BorderLayout.CENTER);
     outerPanel.add(Box.createVerticalStrut(20), BorderLayout.SOUTH);
     add(outerPanel, BorderLayout.CENTER);
     outerPanel.add(new Panel(), BorderLayout.WEST); 
     outerPanel.add(new Panel(), BorderLayout.EAST); 
     
    }
    
    private boolean isAdjacent(int index1, int index2) {
        return (index1==index2-1 && index2%3!=0) || 
               (index1==index2+1 && index1%3!=0) || 
               (index1==index2-3)|| 
               (index1==index2+3);
    }

    private void swapButtons(int index1, int index2) {
        String tempLabel=buttons[index1].getLabel();
        buttons[index1].setLabel(buttons[index2].getLabel());
        buttons[index1].setBackground(Color.GRAY);
        buttons[index2].setLabel(tempLabel);
        buttons[index2].setBackground(Color.BLUE);
        buttons[index2].setForeground(Color.WHITE); 
    }

    private boolean isSolved() {
        for (int i=0;i<8;i++) {
            if (buttons[i]==null || !buttons[i].getLabel().equals(String.valueOf(i+1))) {
                return false;
            }
        }
        return buttons[8]!=null && buttons[8].getLabel().isEmpty();
    }
    
    private void handleGameCompletion() {
        if (stepCount<bestScore) {
            bestScore=stepCount;
            saveBestScore();
            showWinMessage("You solved the puzzle in " + stepCount + " steps! New best score!");
        } else {
            showWinMessage("You solved the puzzle in " + stepCount + " steps!");
        }
    }
	
    private void showWinMessage(String message) {
        if (bestScore==Integer.MAX_VALUE) {
            message1="No best score yet! Be the first to set a record!";
        } else {
            message1="Best Score: " + bestScore + " steps. Try to beat it!";
        }
        
        pauseGame();
        showSuccessMessage(message);    
    }
    
    private void shuffleNumbers() {
        do {
            Collections.shuffle(numbers);
        } while (!isSolvable() || isSolved());
    }

    private boolean isSolvable() {
        int inversions=0;
        for (int i=0;i<numbers.size()-1;i++) {
            for (int j=i+1;j<numbers.size();j++) {
                if (numbers.get(i)!=0&&numbers.get(j)!=0&&numbers.get(i)>numbers.get(j)) {
                    inversions++;
                }
            }
        }
        return inversions%2==0;
    }

    private void savePreviousState() {
        previousState.clear();
        for (Button button : buttons) {
            previousState.add(button.getLabel().isEmpty() ? 0 : Integer.parseInt(button.getLabel()));
        }
    }
    
    private void restartGame() {
        updateButtons();
        shuffleNumbers();
        stepCount=0; 
        incstepCount=0; 
        clearIncStepCount();
        emptyIndex=numbers.indexOf(0);
        elapsedTime=0;
        timerLabel.setText("Time: 0s");
        timer.stop();
        timer.start(); 
 
        if(isPaused){
            isPaused=false;
            pauseResumeButton.setLabel("Pause");
            timer.start();

            for (Button button:buttons) {
                button.setEnabled(true); 
            }
        }
    }

    private void resetGame() {
        updateButtons();
        stepCount=0; 
        emptyIndex = numbers.indexOf(0);
        incstepCount = 0; 
        clearIncStepCount();
        elapsedTime = 0;
        timerLabel.setText("Time: 0s");
        timer.stop();
        timer.start(); 
        if (isPaused) {
            isPaused = false;
            pauseResumeButton.setLabel("Pause");
            timer.start();

            for (Button button : buttons) {
                button.setEnabled(true); 
            }
        }
    }

    private void updateButtons() {
        for (int i = 0; i < 9; i++) {
            buttons[i].setLabel(numbers.get(i) == 0 ? "" : String.valueOf(numbers.get(i)));
           if(numbers.get(i) == 0) {
        	   buttons[i].setBackground(Color.GRAY);
           }
           else {
        	   buttons[i].setBackground(Color.BLUE);
               buttons[i].setForeground(Color.WHITE); 
           }
        }
    }

    private void loadBestScore() {
    	if (inputStream == null) {
            System.out.println("File not found!");
            return;
        }
    	 if (!resourceExists(resourcePath)) {
    		   bestScore = Integer.MAX_VALUE; 
   	        return;
         } 
    	    try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
    	        String line = reader.readLine();
    	        if (line != null && !line.isEmpty()) {
    	            bestScore = Integer.parseInt(line);
    	        } else {
    	            bestScore = Integer.MAX_VALUE; 
    	        }
    	    } catch (IOException | NumberFormatException e) {
    	        bestScore = Integer.MAX_VALUE; 
    	    }
    }

    private void saveBestScore() {
    	  try (BufferedWriter writer = new BufferedWriter(new Writer(inputStream) {
			
			@Override
			public void write(char[] cbuf, int off, int len) throws IOException {
			}
			
			@Override
			public void flush() throws IOException {	
			}
			
			@Override
			public void close() throws IOException {
			}
		})) {
            writer.write(String.valueOf(bestScore));
        } catch (IOException e) {
            System.out.println("Error saving the best score: " + e.getMessage());
        }
    }

    private void showBestScore() {
        System.out.println("Best Score: " + (bestScore == Integer.MAX_VALUE ? "None" : bestScore + " steps"));
    }
    
    private void pauseGame() {
        isPaused = true;
        pauseResumeButton.setLabel("Resume");
        timer.stop();

        for (Button button : buttons) {
            button.setEnabled(false); 
        }
    }

    private void togglePauseResume() {
        if (isPaused) {
            isPaused = false;
            pauseResumeButton.setLabel("Pause");
            timer.start();

            for (Button button : buttons) {
                button.setEnabled(true); 
            }
        } else {
            isPaused = true;
            pauseResumeButton.setLabel("Resume");
            timer.stop();

            for (Button button : buttons) {
                button.setEnabled(false); 
            }
        }
        }
    
    
    private void startTimer() {
        timer = new Timer(1000, e -> {
            elapsedTime++;
            timerLabel.setText("Time: " + elapsedTime + "s");
        });
        timer.start();
    }
    private void incrementStepCount() {
        if (!isPaused) {
        	incstepCount++;
        	stepLabel.setText("Steps:  " + incstepCount);
        }
        else {
        	 stepLabel.setText("Steps:  " + 0);
        }
    }
    
    private void clearIncStepCount() {
        	 stepLabel.setText("Steps:  " + 0);
    }
    
    private static void showSuccessMessage(String message) {
    	try {
    		 Dialog winDialog =new Dialog((Frame) null, "Congratulations!", true);
             winDialog.setLayout(new FlowLayout());
             winDialog.setSize(300, 150);
             winDialog.add(new Label(message));
             winDialog.add(new Label(message1));
             centerDialog(winDialog);
             Button okButton = new Button("OK");
             okButton.addActionListener(e -> winDialog.dispose());
             winDialog.add(okButton);
             winDialog.setVisible(true);
		} catch (Exception e) {
			System.err.println("showSuccessMessage error:"+e);
		}
    }
    
    public static boolean resourceExists(String resourcePath) {
        InputStream inputStream = NumericGamePuzzle.class.getClassLoader().getResourceAsStream(resourcePath);
        return inputStream != null;
    }

    public static void main(String[] args) {
        new NumericGamePuzzle();
    }
}
 