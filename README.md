#Build Project
mvn clean install

#Run Application
mvn spring-boot:run

#Verifiy application health
curl http://localhost:8080/actuator/health