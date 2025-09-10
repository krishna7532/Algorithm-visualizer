import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

/**
 * The main application class for the Algorithm Visualizer.
 * This class sets up the main window (JFrame) and all the UI components.
 */
public class AlgorithmVisualizerApp {

    private JFrame frame;
    private VisualizerPanel visualizerPanel;
    private JPanel controlPanel;
    private JComboBox<String> algorithmComboBox;
    private JButton sortButton;
    private JButton resetButton;

    private int[] array;
    private SwingWorker<Void, Void> activeWorker;

    private static final int ARRAY_SIZE = 100;
    private static final int MAX_VALUE = 500;
    private static final int ANIMATION_DELAY_MS = 15;

    public AlgorithmVisualizerApp() {
        // --- Initialize the main application window ---
        frame = new JFrame("Algorithm Visualizer");
        frame.setSize(1000, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);

        // --- Create the custom panel for visualization ---
        visualizerPanel = new VisualizerPanel();
        visualizerPanel.setBackground(Color.BLACK);
        frame.add(visualizerPanel, BorderLayout.CENTER);

        // --- Create the control panel for user interaction ---
        controlPanel = new JPanel();
        controlPanel.setBackground(Color.DARK_GRAY);

        String[] algorithms = {"Bubble Sort", "Insertion Sort", "Quick Sort"};
        algorithmComboBox = new JComboBox<>(algorithms);
        controlPanel.add(new JLabel("Algorithm:"));
        controlPanel.add(algorithmComboBox);

        sortButton = new JButton("Sort");
        controlPanel.add(sortButton);

        resetButton = new JButton("Reset");
        controlPanel.add(resetButton);

        frame.add(controlPanel, BorderLayout.SOUTH);

        // --- Add functionality to the buttons ---
        addListeners();

        // --- Generate the initial array and make the window visible ---
        resetArray();
        frame.setVisible(true);
    }

    /**
     * Sets up the ActionListeners for the buttons to handle user input.
     */
    private void addListeners() {
        resetButton.addActionListener(e -> resetArray());

        sortButton.addActionListener(e -> {
            // Disable buttons during sorting to prevent conflicts
            sortButton.setEnabled(false);
            resetButton.setEnabled(false);
            algorithmComboBox.setEnabled(false);

            String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();

            // Cancel any previous sorting task before starting a new one
            if (activeWorker != null && !activeWorker.isDone()) {
                activeWorker.cancel(true);
            }

            // Create and execute the appropriate sorting worker based on user selection
            switch (selectedAlgorithm) {
                case "Bubble Sort":
                    activeWorker = new BubbleSortWorker(array, visualizerPanel, this);
                    break;
                case "Insertion Sort":
                    activeWorker = new InsertionSortWorker(array, visualizerPanel, this);
                    break;
                case "Quick Sort":
                    activeWorker = new QuickSortWorker(array, visualizerPanel, this);
                    break;
            }
            activeWorker.execute();
        });
    }

    /**
     * Generates a new random array and updates the visualization panel.
     */
    private void resetArray() {
        // Cancel any active sorting task
        if (activeWorker != null && !activeWorker.isDone()) {
            activeWorker.cancel(true);
        }
        this.array = generateRandomArray(ARRAY_SIZE, MAX_VALUE);
        visualizerPanel.setArray(this.array);
        enableControls(); // Re-enable buttons after reset
    }

    /**
     * A callback method for SwingWorkers to call when they are finished.
     * This re-enables the UI controls.
     */
    public void onSortFinished() {
        enableControls();
    }

    private void enableControls() {
        sortButton.setEnabled(true);
        resetButton.setEnabled(true);
        algorithmComboBox.setEnabled(true);
    }

    /**
     * Helper method to generate an array of random integers.
     */
    private static int[] generateRandomArray(int size, int maxValue) {
        int[] array = new int[size];
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(maxValue) + 1;
        }
        return array;
    }

    // --- Main method to run the application ---
    public static void main(String[] args) {
        // Ensure the UI is created on the Event Dispatch Thread for thread safety
        SwingUtilities.invokeLater(AlgorithmVisualizerApp::new);
    }

    // =================================================================================
    // INNER CLASSES
    // =================================================================================

    /**
     * Custom JPanel for drawing the array visualization.
     */
    class VisualizerPanel extends JPanel {
        private int[] array;

        public void setArray(int[] array) {
            this.array = array;
            repaint(); // Trigger a redraw
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (array == null) return;

            int panelWidth = getWidth();
            int panelHeight = getHeight();
            double barWidth = (double) panelWidth / array.length;

            int maxVal = 0;
            for (int val : array) {
                if (val > maxVal) maxVal = val;
            }

            for (int i = 0; i < array.length; i++) {
                int barHeight = (int) (((double) array[i] / maxVal) * (panelHeight * 0.95));
                int x = (int) (i * barWidth);
                int y = panelHeight - barHeight;

                g.setColor(Color.CYAN);
                g.fillRect(x, y, (int) Math.ceil(barWidth), barHeight);
            }
        }
    }

    /**
     * SwingWorker for running the Bubble Sort algorithm in the background.
     */
    class BubbleSortWorker extends SwingWorker<Void, Void> {
        private int[] array;
        private VisualizerPanel panel;
        private AlgorithmVisualizerApp app;

        public BubbleSortWorker(int[] array, VisualizerPanel panel, AlgorithmVisualizerApp app) {
            this.array = array;
            this.panel = panel;
            this.app = app;
        }

        @Override
        protected Void doInBackground() throws Exception {
            for (int i = 0; i < array.length - 1; i++) {
                for (int j = 0; j < array.length - i - 1; j++) {
                    if (isCancelled()) return null;

                    if (array[j] > array[j + 1]) {
                        int temp = array[j];
                        array[j] = array[j + 1];
                        array[j + 1] = temp;

                        panel.repaint();
                        Thread.sleep(ANIMATION_DELAY_MS / 2); // Faster delay for bubble sort
                    }
                }
            }
            return null;
        }

        @Override
        protected void done() {
            app.onSortFinished(); // Re-enable controls when sorting is complete
        }
    }

    /**
     * SwingWorker for running the Insertion Sort algorithm in the background.
     */
    class InsertionSortWorker extends SwingWorker<Void, Void> {
        private int[] array;
        private VisualizerPanel panel;
        private AlgorithmVisualizerApp app;

        public InsertionSortWorker(int[] array, VisualizerPanel panel, AlgorithmVisualizerApp app) {
            this.array = array;
            this.panel = panel;
            this.app = app;
        }

        @Override
        protected Void doInBackground() throws Exception {
            for (int i = 1; i < array.length; i++) {
                int key = array[i];
                int j = i - 1;
                while (j >= 0 && array[j] > key) {
                    if (isCancelled()) return null;
                    array[j + 1] = array[j];
                    j = j - 1;

                    panel.repaint();
                    Thread.sleep(ANIMATION_DELAY_MS);
                }
                array[j + 1] = key;
                panel.repaint();
                Thread.sleep(ANIMATION_DELAY_MS);
            }
            return null;
        }

        @Override
        protected void done() {
            app.onSortFinished();
        }
    }

    /**
     * SwingWorker for running the Quick Sort algorithm in the background.
     */
    class QuickSortWorker extends SwingWorker<Void, Void> {
        private int[] array;
        private VisualizerPanel panel;
        private AlgorithmVisualizerApp app;

        public QuickSortWorker(int[] array, VisualizerPanel panel, AlgorithmVisualizerApp app) {
            this.array = array;
            this.panel = panel;
            this.app = app;
        }

        @Override
        protected Void doInBackground() throws Exception {
            quickSort(0, array.length - 1);
            return null;
        }

        private void quickSort(int low, int high) throws InterruptedException {
            if (low < high) {
                int pi = partition(low, high);
                quickSort(low, pi - 1);
                quickSort(pi + 1, high);
            }
        }

        private int partition(int low, int high) throws InterruptedException {
            int pivot = array[high];
            int i = (low - 1);
            for (int j = low; j < high; j++) {
                if (isCancelled()) throw new InterruptedException();

                if (array[j] < pivot) {
                    i++;
                    int temp = array[i];
                    array[i] = array[j];
                    array[j] = temp;

                    panel.repaint();
                    Thread.sleep(ANIMATION_DELAY_MS);
                }
            }

            int temp = array[i + 1];
            array[i + 1] = array[high];
            array[high] = temp;

            panel.repaint();
            Thread.sleep(ANIMATION_DELAY_MS);

            return i + 1;
        }

        @Override
        protected void done() {
            app.onSortFinished();
        }
    }
}
