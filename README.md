# Code Dependency Visualizer

A beautiful, professional desktop developer tool built with core Java Swing. It analyzes a Java project and visually displays the relationships between classes and files using a modern node-based graph.

## ✨ Features
* **Modern Dark Theme UI**: A stunning, full-bleed interactive canvas with a `#0f0f0f` palette and soft glow effects.
* **Two Visualization Modes**: 
  * **Graph View**: A force-directed floating layout of your project architecture.
  * **Sequential View**: A structured, lifeline-based sequence diagram of dependencies.
* **Interactive Canvas**: Pan (middle-click drag or space+drag), smooth scroll-wheel zoom, node dragging, and selection.
* **Minimap**: Bird's-eye thumbnail of the full project graph with a draggable viewport box.
* **Deep Integration**: Double-click any node to instantly open that Java source `.java` file in your default code editor.
* **Zero Dependencies**: Built entirely using just `java.awt`, `javax.swing`, and standard `java.util`!

## 🚀 How to Run

### Option 1: Double-Click the Executable
Download the `CodeDependencyVisualizer.jar` from the **Releases** page on GitHub, and simply double-click it to run! You must have a Java Runtime Environment (JRE) installed on your system.

### Option 2: Compile & Run from Source
Since this project uses zero external dependencies, you can compile and run it instantly with your standard JDK.

**1. Compile**
```bash
javac -d out -sourcepath src src/com/depviz/Main.java src/com/depviz/**/*.java
```

**2. Run**
```bash
java -cp out com.depviz.Main
```

## 🛠️ Usage
1. Click the **Open Project** icon in the floating left toolbar.
2. Select any local folder containing `.java` source code.
3. Click the **Analyze** icon (`▶`).
4. Explore your project architecture graphically!

## 📸 Screenshots
*(Add screenshots of the Graph panel and Sequence panel here!)*

---
*Built entirely with Core Java Swing.*
