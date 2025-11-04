<!--
<script type="text/javascript" src="http://cdn.mathjax.org/mathjax/latest/MathJax.js?config=TeX-AMS-MML_HTMLorMML"></script>
-->

# Sliding-Puzzle-Game

A classic **3×3 Sliding Puzzle Game** implemented in **Java AWT**, where the player must arrange numbered tiles (1–8) in order by sliding them into the empty space.  
The game includes features like **step counting**, **timer**, **pause/resume**, **best score tracking**, and **reset/restart** options.

---

## Features

**Interactive GUI** — Built using Java AWT with buttons and layout managers.  
**Step Counter** — Tracks the number of moves made.  
**Timer** — Displays the elapsed time during gameplay.  
**Pause/Resume Functionality** — Temporarily freezes the game and timer.  
**Best Score Tracking** — Saves and displays the minimum number of steps achieved.  
**Reset & Restart Options** — Reset keeps the current configuration; Restart shuffles tiles anew.  
**Game Completion Popup** — Displays a congratulatory message and current/best scores.  
**Auto-Centered Window & Dialogs** — UI automatically centers on the screen.  
**Solvable Shuffling Algorithm** — Ensures each random configuration is solvable.

---

## Gameplay Instructions

1. The puzzle consists of **8 numbered tiles (1–8)** and **one empty space**.  
2. Click a tile adjacent to the empty space to **slide it** into the empty spot.  
3. Continue sliding until the tiles are arranged as:  
$$
I = \begin{bmatrix}
1 & 2 & 3 \\
4 & 5 & 6\\
7 & 8
\end{bmatrix}
$$  
5. The game ends when the above order is achieved.  
6. A dialog box will appear showing your total **steps** and whether you’ve achieved a **new best score**.

---

## GUI Layout

**Header Panel:**  
- Displays current step count and elapsed time.  
- Includes the **Pause/Resume** button.

**Game Panel (Center):**  
- 3×3 grid of buttons representing puzzle tiles.  
- Blue tiles for numbers, grey for the empty slot.

**Footer Panel:**  
- Contains **Reset** and **Restart** buttons.  

<img width="350" height="500" alt="game1" src="https://github.com/user-attachments/assets/ef97c76d-fd12-4405-809e-4304bac5532d" />


---

## Button Controls

| Button | Function |
|---------|-----------|
| **Pause/Resume** | Pauses or resumes the game and timer. |
| **Reset** | Resets steps/timer but keeps current board configuration. |
| **Restart** | Shuffles tiles for a new game. |
| **OK** | Closes the win dialog after solving the puzzle. |

---

## How It Works (Internals)

### Core Logic

- **`isAdjacent()`** — Checks if a clicked tile is adjacent to the empty slot (valid move).  
- **`swapButtons()`** — Swaps the labels (and colors) of clicked and empty tiles.  
- **`isSolved()`** — Verifies if the current state matches the solved configuration.  
- **`shuffleNumbers()`** — Randomizes the tiles while ensuring a solvable puzzle using inversion count.  
- **`handleGameCompletion()`** — Displays win dialog and updates best score if applicable.

### Timer & Step Counting
- The timer (`javax.swing.Timer`) updates every second.
- The step counter increments on each valid move (unless paused).

### Pause/Resume Logic
- Pausing disables all buttons and stops the timer.
- Resuming re-enables buttons and restarts the timer.

---

## Best Score Handling

- The game attempts to read the **best score** from `best_score.txt` in the resource directory.
- If the file exists and contains a valid score, it’s loaded at startup.
- When a new best score is achieved, it’s written back to the file.
- If the resource is missing, the best score defaults to infinity.

