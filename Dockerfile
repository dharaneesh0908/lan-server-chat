# Use official Java runtime as base image
FROM eclipse-temurin:17-jdk

# Set working directory
WORKDIR /app

# Copy all project files into the container
COPY . /app

# Compile the Java source files inside the package folder
RUN javac dharan/ChatServer.java dharan/ChatClient.java

# Expose the server port (adjust if your code uses another)
EXPOSE 5000

# Run the ChatServer class from its package
CMD ["java", "dharan.ChatServer"]