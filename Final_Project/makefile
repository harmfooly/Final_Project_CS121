# Makefile for Minigames (Daily Games)

JAVAC = javac
JAVA  = java
MAIN  = Game

.PHONY: all run clean cleandata

# Default target: compile every .java file
all:
	$(JAVAC) *.java

# Build (if needed) and start the program at the login screen
run: all
	$(JAVA) $(MAIN)

# Remove compiled class files
clean:
	rm -f *.class

# Remove compiled files AND saved data (resets to sample players)
cleandata: clean
	rm -f players.ser admin.ser scores.csv