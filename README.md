# TallerV3 — Microservicios con Spring Boot + RabbitMQ + PostgreSQL

Proyecto con 2 microservicios (**order-service** e **inventory-service**) comunicados de forma asíncrona con **RabbitMQ** y persistencia en **PostgreSQL** (todo en Docker).

## Estructura del proyecto

TallerV3/
├─ order-service/
├─ inventory-service/
└─ db/
└─ init/
├─ docker-compose.yml
└─ 01-create-dbs.sql


---

## Requisitos
- Java 21
- Maven 3.9+
- Docker Desktop (con docker compose)
- Postman (opcional para pruebas)

---

## 1) Levantar infraestructura (RabbitMQ + PostgreSQL)
Ubícate en la carpeta donde está el `docker-compose.yml`:

```bash
cd db/init
docker compose up -d


Verifica contenedores:

docker ps

RabbitMQ (UI)

URL: http://localhost:15672

Usuario: guest

Password: guest

PostgreSQL

Host: localhost

Puerto: 5432

Usuario: app

Password: app

Bases: orders_db, inventory_db

Ver bases (opcional):

docker exec -it postgres_ms psql -U app -d postgres -c "\l"

2) Levantar microservicios
A) order-service

Desde la raíz del proyecto:

cd order-service
mvn spring-boot:run


URL: http://localhost:8081

B) inventory-service

En otra terminal:

cd inventory-service
mvn spring-boot:run
(O simplemente corre normalmente)

URL: http://localhost:8082

3) Pruebas rápidas (Postman)
3.1 Ver stock (Inventory)

GET

http://localhost:8082/api/v1/stock/f1ea5eda-44fc-42c7-ac5a-b648261436f1

3.2 Crear orden (Order)

POST

http://localhost:8081/api/v1/orders


Body (JSON):

{
  "items": [
    {
      "productId": "f1ea5eda-44fc-42c7-ac5a-b648261436f1",
      "quantity": 2
    }
  ]
}

3.3 Consultar estado de la orden (Order)

GET

http://localhost:8081/api/v1/orders/{orderId}


Estados posibles:

PENDING (inmediato)

CONFIRMED (stock aprobado)

CANCELLED (sin stock, incluye reason)

Al inicio no habra estock, esto es para probar el estado de cancelled. Realizar lo siguiente.

Abrir cualquier cmd y poner: 

docker exec -it postgres_ms psql -U app -d inventory_db

SELECT * FROM product_stock;

Despues de eso probar denuevo: 

4) Pruebas rápidas (Postman)
4.1 Ver stock (Inventory)

GET

http://localhost:8082/api/v1/stock/f1ea5eda-44fc-42c7-ac5a-b648261436f1

4.2 Crear orden (Order)

POST

http://localhost:8081/api/v1/orders


Body (JSON):

{
  "items": [
    {
      "productId": "f1ea5eda-44fc-42c7-ac5a-b648261436f1",
      "quantity": 2
    }
  ]
}

4.3 Consultar estado de la orden (Order)

GET

http://localhost:8081/api/v1/orders/{orderId}



INSERT INTO product_stock(product_id, available)
VALUES ('f1ea5eda-44fc-42c7-ac5a-b648261436f1', 10);

5) Apagar todo
Infraestructura Docker
cd db/init
docker compose down

(Opcional) Borrar volúmenes (reinicio total)
docker compose down -v

Notas

El flujo es asíncrono (event-driven) usando RabbitMQ:

order-service publica order.created

inventory-service consume, valida/descuenta stock y publica stock.result

order-service consume stock.result y actualiza la orden


