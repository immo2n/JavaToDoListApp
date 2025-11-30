# ToDo List App

A simple and efficient task management application built with Java Swing.

![Main Task List](screenshot/MainList.png)

## Features

- Task management by date
- Round robin algorithm for task distribution
- Color-coded task types (Work, Study, Sports, Movies, Meditation)
- Persistent storage with JSON files
- Separate Done and Due task sections
- Date navigation (Yesterday, Today, Tomorrow, Calendar picker)

## Round Robin Algorithm

![Round Robin Feature](screenshot/RoundRobin.png)

### What is Round Robin?

The Round Robin algorithm in this application redistributes tasks in the "Due Tasks" list to ensure more even distribution. By default, new tasks are added to the bottom of the list, which can lead to an unbalanced view where older tasks remain at the top and newer tasks accumulate at the bottom.

When Round Robin is enabled, tasks are rearranged using an interleaving pattern that distributes them more evenly throughout the list.

### How It Works

The algorithm uses an alternating pattern that takes tasks from different positions:
- **Start position** (beginning of list)
- **End position** (end of list)
- **Middle position** (center of list)

It alternates between these positions to create a more balanced distribution.

### Example

#### Before Round Robin (Default Behavior)

When tasks are added chronologically, they appear in order:

```
1. Work - "Complete project report"
2. Study - "Read chapter 5"
3. Work - "Update documentation"
4. Study - "Review notes"
5. Work - "Fix bugs"
6. Study - "Prepare for exam"
```

Notice how tasks of the same type cluster together.

#### After Round Robin (Enabled)

With Round Robin enabled, tasks are redistributed:

```
1. Work - "Complete project report"     (from start)
2. Study - "Prepare for exam"          (from end)
3. Work - "Fix bugs"                    (from middle)
4. Study - "Review notes"               (from end-1)
5. Work - "Update documentation"       (from middle+1)
6. Study - "Read chapter 5"             (from start+1)
```

Now tasks are more evenly distributed, making it easier to see variety and preventing task type clustering.

### Visual Example

**Without Round Robin:**
```
Due Tasks:
1. [Work] Task A
2. [Work] Task B
3. [Work] Task C
4. [Study] Task D
5. [Study] Task E
6. [Study] Task F
```

**With Round Robin:**
```
Due Tasks:
1. [Work] Task A
2. [Study] Task F
3. [Work] Task C
4. [Study] Task E
5. [Work] Task B
6. [Study] Task D
```

### When to Use Round Robin

- **Enable Round Robin** when you want:
  - More visual variety in your task list
  - Better distribution of different task types
  - To prevent clustering of similar tasks
  - A more balanced view of your workload

- **Disable Round Robin** when you want:
  - Tasks in chronological order (newest at bottom)
  - To see tasks exactly as they were added
  - Traditional list ordering

### How to Use

1. Look for the "Round Robin: OFF" button in the date selector row
2. Click the button to toggle it to "Round Robin: ON" (button turns green)
3. The task list will automatically rearrange
4. Click again to disable (button turns gray)

### Technical Details

- Round Robin only affects tasks in the "Due Tasks" section
- Completed tasks in "Done Tasks" are not rearranged
- The algorithm preserves all task data (type, description, date)
- Serial numbers update to reflect the new order
- Changes are visual only - the underlying data order in the JSON file remains unchanged

## Data Storage

Tasks are stored in JSON format in the `data/` folder. Each day's tasks are saved in a separate file named with an MD5 hash of the date (e.g., `3cbfd13db1d7ea8d5f6c5f44c0902abd.json`).

## Task Types

Tasks can be categorized into 5 types, each with a distinct color:

- **Work** - Amber/Yellow
- **Study** - Blue
- **Sports** - Green
- **Movies** - Purple
- **Meditation** - Red/Pink

## Usage

### Adding a Task

![Add Task Page](screenshot/AddTask.png)

1. **Add a Task:**
   - Click the "+ Add Task" button
   - Select task type, enter description, and choose date
   - Click "Save Task"

2. **Mark Task as Done:**
   - Click the "Mark Done" button on any task in the Due Tasks list
   - The task will move to the Done Tasks section

3. **Navigate Dates:**
   - Use "← Yesterday" and "Tomorrow →" buttons
   - Click the calendar icon (📅) to pick a specific date

4. **Toggle Round Robin:**
   - Click "Round Robin: OFF/ON" button in the date selector row

## Building and Running

This is a Java Swing application using Gradle. The application can be compiled for both Linux and Windows.

### Building for Both Platforms

The application creates a single JAR file that works on both Linux and Windows.

**On Linux:**
```bash
# Build the application
./build.sh

# Or manually:
./gradlew clean buildAll

# Run the application
./run.sh

# Or manually:
java -jar build/libs/ToDoList-1.0-all.jar
```

**On Windows:**
```batch
REM Build the application
build.bat

REM Or manually:
gradlew.bat clean buildAll

REM Run the application
run.bat

REM Or manually:
java -jar build\libs\ToDoList-1.0-all.jar
```

### Development

For development, you can also run directly:

```bash
# Linux/Mac
./gradlew run

# Windows
gradlew.bat run
```

Or run the `Main.java` class directly from your IDE.

### Requirements

- Java 11 or higher
- The JAR file includes all dependencies (Gson), so no additional libraries needed

## Dependencies

- Java Swing (included in JDK)
- Gson 2.10.1 (for JSON serialization)

## License

This project is created for educational purposes.

