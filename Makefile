.PHONY: compile build up down test deploy-k8s rollback clean

compile:
	cd services/user-service && mvn clean compile
	cd services/product-service && mvn clean compile
	cd services/order-service && mvn clean compile
	cd services/notification-service && mvn clean compile

test:
	cd services/user-service && mvn clean test
	cd services/product-service && mvn clean test
	cd services/order-service && mvn clean test
	cd services/notification-service && mvn clean test

build:
	cd scripts && bash build-all.sh

up:
	docker compose -f infrastructure/docker/docker-compose.yml -f infrastructure/docker/docker-compose.override.yml up -d

down:
	docker compose -f infrastructure/docker/docker-compose.yml -f infrastructure/docker/docker-compose.override.yml down

deploy-k8s:
	cd scripts && bash deploy-k8s.sh

rollback:
	cd scripts && bash rollback.sh

clean:
	docker system prune -f
