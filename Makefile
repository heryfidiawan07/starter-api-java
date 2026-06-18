build:
	./mvnw.cmd package -DskipTests

run:
	./mvnw.cmd spring-boot:run

compile:
	./mvnw.cmd compile

test:
	./mvnw.cmd test

clean:
	./mvnw.cmd clean

.PHONY: build run compile test clean
