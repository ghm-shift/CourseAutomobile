FROM eclipse-temurin:17-jre
WORKDIR /app
COPY out/course-automobile.jar course-automobile.jar
ENTRYPOINT ["java", "-jar", "course-automobile.jar"]
CMD ["--auto"]