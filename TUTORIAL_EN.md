### **User Guide for the "Symmetry Analyzer" Application**

#### **1. Concept and Overall Goal of the Application**

**Symmetry Analyzer** is an educational tool designed for the interactive study of the concept of symmetry in a two-dimensional space. The application is intended for students, teachers, and anyone interested in geometry, allowing them not just to observe, but to actively experiment with axes of symmetry.

**The main goal** is to provide users with a "sandbox" for exploring two key aspects of symmetry:
*   **Analysis:** Checking existing shapes for the presence of symmetry axes.
*   **Synthesis:** Creating new symmetrical shapes based on a drawn half.

The application consists of three main screens: a Splash Screen, a Main Menu, and two working "laboratories" — "Symmetry Analyzer" and "Symmetry Creator".

---

#### **2. Description of Screens and Their Functionality**

##### **2.1. Splash Screen**

*   **Purpose:** This is the first screen the user sees when launching the application. Its purpose is to welcome the user and create a visual association with the theme of symmetry.
*   **What happens:** The screen displays the application's name, "Symmetry Analyzer," and a logo in the form of a stylized butterfly, a classic example of symmetry in nature. The screen is active for 2 seconds, after which it automatically transitions to the Main Menu. No user action is required.

##### **2.2. Main Menu (MainActivity)**

*   **Purpose:** Serves as a navigation hub from which the user can enter one of the two main modes of operation.

*   **Interface Elements:**
    *   **"DRAWING ACTIVITY" Button:** Pressing this button takes the user to the "Symmetry Analyzer" mode.
    *   **"SYMMETRY DRAWING ACTIVITY" Button:** Pressing this button takes the user to the "Symmetry Creator" mode.

##### **2.3. "Symmetry Analyzer" Activity (DrawingActivity)**

*   **Goal:** To investigate a hand-drawn figure for the presence of symmetry axes.
*   **Interface and Controls:**
    *   **Drawing Canvas:** The main part of the screen where the user can freely draw any shape in black.
    *   **"Help" Button:** Opens a slide-up "bottom sheet" with brief instructions in English on how to use this screen.
    *   **"Clear" Button:** Completely clears the canvas of all drawings and found axes.
    *   **"Manual" Button:** Allows checking if a figure is symmetrical about one specific line drawn by the user.
    *   **"Auto" Button:** Starts an algorithm to find all possible axes of symmetry for the drawn figure.

*   **Step-by-Step Workflow:**

    1.  **Drawing:** The user draws any figure on the canvas.
    2.  **Choosing the Analysis Mode:**

        *   **If "Manual" is selected:**
            a. The application switches to line drawing mode (the cursor turns red).
            b. The user draws a straight line anywhere on the canvas.
            c. As soon as the user lifts their finger, a "Analyzing..." dialog box appears.
            d. The application programmatically "reflects" each point of the figure across the drawn line and checks if the reflected point coincides with another point of the original figure. To account for drawing inaccuracies, the check is performed in a small vicinity of the point.
            e. Upon completion of the analysis, a dialog box appears with the result: "The figure is symmetric" or "The figure is not symmetric".

        *   **If "Auto" is selected:**
            a. An "Analyzing..." dialog box immediately appears on the screen.
            b. The application first calculates the **center of mass (centroid)** of the drawn figure.
            c. Then, "test" lines are drawn through this center at all angles from 0 to 180 degrees, with a step of 1 degree.
            d. For each such test line, the application performs a symmetry check (similar to the manual mode).
            e. If the check for any line is successful, that line is saved in the list of found axes.
            f. After checking all angles, the application displays all found symmetry axes in blue directly on the canvas.

            g. A dialog box appears with a summary message, for example: "Found 2 symmetry axes".

##### **2.4. "Symmetry Creator" Activity (SymmetryDrawingActivity)**

*   **Goal:** To create a perfectly symmetrical figure by drawing only half of it.
*   **Interface and Controls:**
    *   **Drawing Canvas:** The workspace.
    *   **"Help" Button:** Opens a "bottom sheet" with instructions for this mode.
    *   **"Clear" Button:** Clears the canvas, removing both the original and the reflected parts of the drawing.
    *   **"Draw Line" Button:** Switches the application to the mode for drawing the axis of symmetry.

*   **Step-by-Step Workflow:**

    1.  **Drawing Half a Figure:** The user draws any part of the future pattern on the canvas (e.g., one wing of a butterfly).
    2.  **Switching to Axis Mode:** The user presses the "Draw Line" button.
    3.  **Drawing the Axis of Symmetry:** The user draws a straight red line where the reflection axis should be.
    4.  **Instant Reflection:** As soon as the user lifts their finger, the application immediately performs a mathematical calculation. It approximates the drawn curve with a set of points, finds the "mirror" position for each point relative to the drawn axis, and constructs a reflected curve from these new points.
    5.  **Result:** A complete symmetrical drawing appears on the screen. The original part remains black, and the constructed part is gray, for clarity.
