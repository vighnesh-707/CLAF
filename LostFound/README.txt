Campus Lost and Found (needs JDK 17 or newer)

From the LostFound folder:
  javac -d out src/lostfound/Main.java -sourcepath src
  java -cp out lostfound.Main
Then open http://localhost:8080
Data is kept in memory, so it clears when you stop the program.
