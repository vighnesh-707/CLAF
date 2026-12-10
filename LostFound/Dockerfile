FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY src ./src
RUN javac -d out -sourcepath src src/lostfound/Main.java
CMD ["java", "-cp", "out", "lostfound.Main"]
