package org.todolist;

import org.todolist.Object.Task;
import org.todolist.util.TaskManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskListPage extends JFrame {
    
    private Date currentDate;
    private JLabel dateLabel;
    private JList<TaskItem> dueList;
    private JList<TaskItem> doneList;
    private DefaultListModel<TaskItem> dueListModel;
    private DefaultListModel<TaskItem> doneListModel;
    private List<Task> currentTasks; // Store current tasks for index tracking
    private boolean roundRobinEnabled = false; // Round robin algorithm state
    private JButton roundRobinButton;
    private SimpleDateFormat displayDateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy");
    
    // Wrapper class for task with serial number
    private static class TaskItem {
        Task task;
        int serialNumber;
        int originalIndex;
        
        TaskItem(Task task, int serialNumber, int originalIndex) {
            this.task = task;
            this.serialNumber = serialNumber;
            this.originalIndex = originalIndex;
        }
    }
    
    // Color mapping for task types
    private Color getColorForType(String type) {
        if (type == null) return new Color(200, 200, 200);
        switch (type.toLowerCase()) {
            case "work": return new Color(255, 193, 7); // Amber
            case "study": return new Color(33, 150, 243); // Blue
            case "sports": return new Color(76, 175, 80); // Green
            case "movies": return new Color(156, 39, 176); // Purple
            case "meditation": return new Color(244, 67, 54); // Red/Pink
            default: return new Color(200, 200, 200); // Gray
        }
    }
    
    public TaskListPage() {
        currentDate = new Date();
        initializeUI();
        loadTasks();
    }
    
    private void initializeUI() {
        setTitle("Todo List");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 800);
        setLocationRelativeTo(null);
        
        // Set background color
        getContentPane().setBackground(new Color(245, 245, 250));
        
        // Create main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 250));
        
        // Create header with button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        headerPanel.setBackground(new Color(70, 130, 180));
        
        JLabel headerLabel = new JLabel("ToDo List App");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel, BorderLayout.WEST);
        
        // Button panel for Add Task and About
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        
        JButton addTaskButton = new JButton("+ Add Task");
        addTaskButton.setFont(new Font("Arial", Font.BOLD, 14));
        addTaskButton.setBackground(new Color(255, 255, 255));
        addTaskButton.setForeground(new Color(70, 130, 180));
        addTaskButton.setPreferredSize(new Dimension(120, 35));
        addTaskButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openAddTaskPage();
            }
        });
        
        JButton aboutButton = new JButton("About");
        aboutButton.setFont(new Font("Arial", Font.BOLD, 14));
        aboutButton.setBackground(new Color(255, 255, 255));
        aboutButton.setForeground(new Color(70, 130, 180));
        aboutButton.setPreferredSize(new Dimension(100, 35));
        aboutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAboutDialog();
            }
        });
        
        buttonPanel.add(aboutButton);
        buttonPanel.add(addTaskButton);
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        // Create date selector panel with round robin button
        JPanel dateSelectorPanel = new JPanel(new BorderLayout());
        dateSelectorPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        dateSelectorPanel.setBackground(new Color(255, 255, 255));
        
        // Date label and buttons
        JPanel dateButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dateButtonPanel.setBackground(new Color(255, 255, 255));
        
        JButton yesterdayButton = new JButton("← Yesterday");
        yesterdayButton.setFont(new Font("Arial", Font.PLAIN, 12));
        yesterdayButton.addActionListener(e -> changeDate(-1));
        
        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Arial", Font.BOLD, 16));
        dateLabel.setForeground(new Color(70, 130, 180));
        updateDateLabel();
        
        JButton tomorrowButton = new JButton("Tomorrow →");
        tomorrowButton.setFont(new Font("Arial", Font.PLAIN, 12));
        tomorrowButton.addActionListener(e -> changeDate(1));
        
        // Calendar button
        JButton calendarButton = new JButton("📅");
        calendarButton.setFont(new Font("Arial", Font.PLAIN, 16));
        calendarButton.setPreferredSize(new Dimension(40, 30));
        calendarButton.addActionListener(e -> showDatePicker());
        
        dateButtonPanel.add(yesterdayButton);
        dateButtonPanel.add(dateLabel);
        dateButtonPanel.add(tomorrowButton);
        dateButtonPanel.add(Box.createHorizontalStrut(20));
        dateButtonPanel.add(calendarButton);
        
        // Round robin button on the right side
        roundRobinButton = new JButton("Round Robin: OFF");
        roundRobinButton.setFont(new Font("Arial", Font.PLAIN, 12));
        roundRobinButton.setPreferredSize(new Dimension(150, 28));
        updateRoundRobinButton();
        roundRobinButton.addActionListener(e -> {
            roundRobinEnabled = !roundRobinEnabled;
            updateRoundRobinButton();
            loadTasks();
        });
        
        dateSelectorPanel.add(dateButtonPanel, BorderLayout.WEST);
        dateSelectorPanel.add(roundRobinButton, BorderLayout.EAST);
        
        // Create main content area with 2 columns
        JPanel mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setBackground(new Color(245, 245, 250));
        
        // Create 2-column grid for tasks
        JPanel tasksGridPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        tasksGridPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 20, 20));
        tasksGridPanel.setBackground(new Color(245, 245, 250));
        
        // Due section (LEFT)
        JPanel dueSection = createTaskSection("Due Tasks", false);
        
        // Done section (RIGHT)
        JPanel doneSection = createTaskSection("Done Tasks", true);
        
        tasksGridPanel.add(dueSection);
        tasksGridPanel.add(doneSection);
        
        // Combine date selector and tasks in center area
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(245, 245, 250));
        centerPanel.add(dateSelectorPanel, BorderLayout.NORTH);
        centerPanel.add(tasksGridPanel, BorderLayout.CENTER);
        
        // Add components to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Add main panel to frame
        add(mainPanel);
    }
    
    private JPanel createTaskSection(String title, boolean isDone) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(new Color(255, 255, 255));
        section.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel sectionTitle = new JLabel(title);
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 16));
        sectionTitle.setForeground(new Color(70, 130, 180));
        sectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        section.add(sectionTitle, BorderLayout.NORTH);
        
        // Use JList for better performance with large lists
        DefaultListModel<TaskItem> listModel = new DefaultListModel<>();
        JList<TaskItem> taskList = new JList<>(listModel);
        taskList.setCellRenderer(new TaskListCellRenderer());
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setLayoutOrientation(JList.VERTICAL);
        taskList.setVisibleRowCount(-1);
        taskList.setFixedCellHeight(60); // Fixed height for better performance
        
        // Add mouse listener for button clicks
        taskList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int index = taskList.locationToIndex(e.getPoint());
                if (index >= 0 && index < listModel.size()) {
                    TaskItem item = listModel.getElementAt(index);
                    if (item != null) {
                        Rectangle cellBounds = taskList.getCellBounds(index, index);
                        if (cellBounds != null && cellBounds.contains(e.getPoint())) {
                            // Convert click point to cell-relative coordinates
                            int clickX = e.getX() - cellBounds.x;
                            int cellWidth = cellBounds.width;
                            
                            // Done button area (rightmost ~100px)
                            if (clickX >= cellWidth - 100) {
                                // Toggle done status
                                toggleTaskDone(item.task, item.originalIndex);
                            }
                        }
                    }
                }
            }
        });
        
        if (isDone) {
            doneList = taskList;
            doneListModel = listModel;
        } else {
            dueList = taskList;
            dueListModel = listModel;
        }
        
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(255, 255, 255));
        scrollPane.getViewport().setScrollMode(JViewport.BACKINGSTORE_SCROLL_MODE);
        
        section.add(scrollPane, BorderLayout.CENTER);
        
        return section;
    }
    
    private void updateDateLabel() {
        dateLabel.setText(displayDateFormat.format(currentDate));
    }
    
    private void updateRoundRobinButton() {
        if (roundRobinEnabled) {
            roundRobinButton.setText("Round Robin: ON");
            roundRobinButton.setBackground(new Color(76, 175, 80));
            roundRobinButton.setForeground(Color.WHITE);
        } else {
            roundRobinButton.setText("Round Robin: OFF");
            roundRobinButton.setBackground(new Color(200, 200, 200));
            roundRobinButton.setForeground(Color.BLACK);
        }
    }
    
    private void changeDate(int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(currentDate);
        cal.add(Calendar.DAY_OF_MONTH, days);
        currentDate = cal.getTime();
        updateDateLabel();
        loadTasks();
    }
    
    private void showDatePicker() {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(currentDate, null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        
        int result = JOptionPane.showConfirmDialog(
            this,
            spinner,
            "Select Date",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (result == JOptionPane.OK_OPTION) {
            currentDate = (Date) spinner.getValue();
            updateDateLabel();
            loadTasks();
        }
    }
    
    private void loadTasks() {
        // Clear existing tasks
        dueListModel.clear();
        doneListModel.clear();
        
        currentTasks = TaskManager.loadTasks(currentDate);
        
        if (currentTasks.isEmpty()) {
            // Empty state handled by renderer
        } else {
            // Separate done and due tasks
            List<Task> dueTasks = new java.util.ArrayList<>();
            List<Task> doneTasks = new java.util.ArrayList<>();
            
            for (Task task : currentTasks) {
                if (task.isDone()) {
                    doneTasks.add(task);
                } else {
                    dueTasks.add(task);
                }
            }
            
            // Apply round robin to due tasks if enabled
            if (roundRobinEnabled && !dueTasks.isEmpty()) {
                dueTasks = applyRoundRobin(dueTasks);
            }
            
            // Create a map to track original indices
            Map<Task, Integer> taskIndexMap = new HashMap<>();
            for (int i = 0; i < currentTasks.size(); i++) {
                taskIndexMap.put(currentTasks.get(i), i);
            }
            
            // Add due tasks with serial numbers
            int serialNumber = 1;
            for (Task task : dueTasks) {
                int originalIndex = taskIndexMap.getOrDefault(task, -1);
                dueListModel.addElement(new TaskItem(task, serialNumber, originalIndex));
                serialNumber++;
            }
            
            // Add done tasks (continue numbering)
            for (Task task : doneTasks) {
                int originalIndex = taskIndexMap.getOrDefault(task, -1);
                doneListModel.addElement(new TaskItem(task, serialNumber, originalIndex));
                serialNumber++;
            }
        }
    }
    
    /**
     * Apply round robin algorithm to distribute tasks evenly
     * This rearranges tasks so newer ones aren't always at the bottom
     * Strategy: Interleave tasks from different positions (start, middle, end)
     */
    private List<Task> applyRoundRobin(List<Task> tasks) {
        if (tasks.size() <= 1) {
            return tasks;
        }
        
        List<Task> rearranged = new java.util.ArrayList<>();
        int size = tasks.size();
        boolean[] used = new boolean[size];
        
        // Use a pattern that distributes tasks: take from start, end, middle positions alternately
        int start = 0;
        int end = size - 1;
        int mid = size / 2;
        boolean fromStart = true;
        boolean fromEnd = false;
        boolean fromMid = false;
        
        for (int i = 0; i < size; i++) {
            int pos = -1;
            
            if (fromStart && start < size && !used[start]) {
                pos = start;
                start++;
                fromStart = false;
                fromEnd = true;
            } else if (fromEnd && end >= 0 && !used[end]) {
                pos = end;
                end--;
                fromEnd = false;
                fromMid = true;
            } else if (fromMid && mid < size && !used[mid]) {
                pos = mid;
                mid++;
                fromMid = false;
                fromStart = true;
            } else {
                // Find next unused position
                for (int j = 0; j < size; j++) {
                    if (!used[j]) {
                        pos = j;
                        break;
                    }
                }
            }
            
            if (pos >= 0 && pos < size && !used[pos]) {
                rearranged.add(tasks.get(pos));
                used[pos] = true;
            }
        }
        
        return rearranged;
    }
    
    // Custom cell renderer for task list
    private class TaskListCellRenderer extends JPanel implements ListCellRenderer<TaskItem> {
        private JLabel serialLabel;
        private JLabel typeLabel;
        private JLabel descLabel;
        private JLabel doneButtonLabel;
        
        public TaskListCellRenderer() {
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
            ));
            setOpaque(true);
            
            // Serial number
            serialLabel = new JLabel();
            serialLabel.setFont(new Font("Arial", Font.BOLD, 14));
            serialLabel.setForeground(new Color(100, 100, 100));
            serialLabel.setPreferredSize(new Dimension(35, 20));
            serialLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            
            // Type badge
            typeLabel = new JLabel();
            typeLabel.setFont(new Font("Arial", Font.BOLD, 11));
            typeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 2),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
            ));
            typeLabel.setOpaque(true);
            
            // Description
            descLabel = new JLabel();
            descLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            descLabel.setForeground(new Color(50, 50, 50));
            
            // Done button (styled as label for better text color control)
            doneButtonLabel = new JLabel();
            doneButtonLabel.setFont(new Font("Arial", Font.PLAIN, 11));
            doneButtonLabel.setPreferredSize(new Dimension(90, 28));
            doneButtonLabel.setHorizontalAlignment(SwingConstants.CENTER);
            doneButtonLabel.setOpaque(true);
            doneButtonLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            
            // Left panel with serial and type
            JPanel leftTopPanel = new JPanel(new BorderLayout(5, 0));
            leftTopPanel.setOpaque(false);
            leftTopPanel.add(serialLabel, BorderLayout.WEST);
            leftTopPanel.add(typeLabel, BorderLayout.CENTER);
            
            JPanel leftPanel = new JPanel(new BorderLayout(10, 0));
            leftPanel.setOpaque(false);
            leftPanel.add(leftTopPanel, BorderLayout.WEST);
            leftPanel.add(descLabel, BorderLayout.CENTER);
            
            // Right panel with button
            JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
            rightPanel.setOpaque(false);
            rightPanel.add(doneButtonLabel);
            
            add(leftPanel, BorderLayout.CENTER);
            add(rightPanel, BorderLayout.EAST);
        }
        
        @Override
        public Component getListCellRendererComponent(JList<? extends TaskItem> list, TaskItem value,
                int index, boolean isSelected, boolean cellHasFocus) {
            if (value == null) {
                return this;
            }
            
            Task task = value.task;
            Color typeColor = getColorForType(task.getType());
            
            // Set background
            setBackground(new Color(typeColor.getRed(), typeColor.getGreen(), typeColor.getBlue(), 30));
            
            // Serial number
            serialLabel.setText(value.serialNumber + ".");
            
            // Type badge
            typeLabel.setText(capitalizeFirst(task.getType()));
            typeLabel.setForeground(typeColor);
            typeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(typeColor, 2),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
            ));
            typeLabel.setBackground(new Color(typeColor.getRed(), typeColor.getGreen(), typeColor.getBlue(), 50));
            
            // Description
            descLabel.setText(task.getDescription());
            
            // Done button label (visual only, clicks handled by list mouse listener)
            doneButtonLabel.setText(task.isDone() ? "✓ Done" : "Mark Done");
            if (task.isDone()) {
                doneButtonLabel.setBackground(new Color(76, 175, 80));
                doneButtonLabel.setForeground(Color.WHITE);
            } else {
                doneButtonLabel.setBackground(new Color(70, 130, 180));
                doneButtonLabel.setForeground(Color.WHITE);
            }
            
            return this;
        }
    }
    
    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
    
    private void toggleTaskDone(Task task, int index) {
        if (currentTasks != null && index >= 0 && index < currentTasks.size()) {
            Task updatedTask = new Task(task.getType(), task.getDescription(), task.getDate(), !task.isDone());
            TaskManager.updateTaskByIndex(currentDate, index, updatedTask);
            loadTasks();
            // Repaint lists
            if (dueList != null) dueList.repaint();
            if (doneList != null) doneList.repaint();
        }
    }
    
    private void showAboutDialog() {
        String aboutMessage = "<html><body style='width: 300px; padding: 10px;'>" +
            "<h2 style='margin-top: 0;'>ToDo List App</h2>" +
            "<p><b>Version:</b> 1.0</p>" +
            "<p><b>Author:</b> SK Abu Sayeed</p>" +
            "<p><b>Student ID:</b> 0242310005101120 </p>" +
            "<p><b>Institute:</b> Daffodil International University, Dept. of CSE. </p>" +
            "</body></html>";
        
        JOptionPane.showMessageDialog(
            this,
            aboutMessage,
            "About ToDo List App",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    private void openAddTaskPage() {
        AddTaskPage addTaskPage = new AddTaskPage();
        addTaskPage.setVisible(true);
        
        // Add a window listener to refresh the list when the add task page is closed
        addTaskPage.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                loadTasks();
            }
        });
    }
    
    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create and show the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            TaskListPage frame = new TaskListPage();
            frame.setVisible(true);
        });
    }
}
