# NSS semestrální práce – E-shop

## Popis projektu

Tento projekt představuje backendovou aplikaci pro kosmetický e-shop.
Systém umožňuje správu produktů, kategorií, cen, skladových položek, uživatelů, wishlistu, nákupního košíku, objednávek a plateb.

Aplikace je navržena jako sada mikroslužeb. Jednotlivé části systému jsou rozděleny podle odpovědnosti do samostatných služeb.

## Použitá architektura

Projekt používá **microservice architecture**.

Aplikace je rozdělena na tyto služby:

| Služba            | Port | Popis                                                            |
| ----------------- | ---: | ---------------------------------------------------------------- |
| `apiGateway`      | 8080 | Vstupní bod do aplikace, směrování requestů na jednotlivé služby |
| `productService`  | 8081 | Správa produktů, kategorií, cen, hodnocení a skladových položek  |
| `bagService`      | 8082 | Správa košíku, objednávek a plateb                               |
| `userService`     | 8083 | Správa uživatelů a wishlistu                                     |
| `discoveryServer` | 8761 | Eureka Discovery Server pro registraci a vyhledávání služeb       |

## Mapa repozitáře

Repozitář je organizován jako Maven multi-module projekt, kde je každá mikroslužba samostatným modulem ve vlastní složce na úrovni kořene repozitáře.

```text
semestralkanss_eshop/
├── pom.xml                     # rodičovský (parent) Maven modul
│
├── discoveryServer/            # Eureka Discovery Server
│   └── src/main/java/...
│
├── apiGateway/                  # API Gateway (Spring Cloud Gateway)
│   └── src/main/java/eshopGateway/apiGateway/
│       ├── logger/              # LoggerBuilder, LoggerBuilderImpl
│       └── interceptor/         # LoggerInterceptor
│
├── productService/              # katalog produktů, kategorie, ceny, sklad
│   └── src/main/java/eshopProduct/productService/
│       ├── model/
│       ├── service/              # ProductService, CategoryService (cache)
│       ├── controller/
│       ├── security/              # SecurityConfig (in-memory admin)
│       └── kafka/                 # OrderEventConsumer
│
├── bagService/                  # košík, objednávky, platby
│   └── src/main/java/eshopBag/bagService/
│       ├── model/                 # Bag, Order (Builder), OrderItem, Payment
│       ├── service/
│       │   └── payment/           # PaymentStrategy, PaymentStrategyFactory, ...
│       ├── client/                # ProductClient (REST volání do productService)
│       ├── controller/
│       └── kafka/                 # OrderEventProducer
│
├── userService/                  # uživatelé, role, wishlist
│   └── src/main/java/eshopUser/userService/
│       ├── model/                 # User, Role
│       ├── service/
│       ├── controller/
│       ├── security/
│       └── kafka/                 # OrderEventConsumer
│
└── infra/                        # infrastrukturní konfigurace
    ├── kafka/
    │   ├── kafka.yml              # Strimzi Kafka cluster
    │   └── topics.yml             # definice topicu order-created
    └── elk/
        ├── elasticsearch.yaml
        ├── logstash-deployment.yaml
        ├── kibana-deployment.yaml
        └── filebeat.yaml
```

Každá mikroslužba je samostatně buildovatelná a spustitelná (vlastní `pom.xml`, `mvnw`, `Dockerfile`, `docker-compose.yml`) a má vlastní `application.properties` s nastavením portu, databázového připojení a Kafka/Eureka konfigurace.

## Použité technologie

* Java
* Spring Boot
* Spring Web / REST
* Spring Data JPA
* PostgreSQL
* Maven
* Docker / Docker Compose
* Spring Security
* Spring Cloud Gateway
* Spring Cloud LoadBalancer
* Netflix Eureka
* Apache Kafka
* Elasticsearch / ELK Stack
* Hazelcast cache
* MapStruct
* REST API

## Databáze

Každá hlavní mikroslužba používá vlastní PostgreSQL databázi:

* `productService` – produkty, kategorie, ceny, hodnocení, sklad
* `bagService` – košíky, objednávky, položky objednávky, platby
* `userService` – uživatelé, role, wishlist

## Cache

Cache je použita v `productService` pomocí Hazelcastu.

Používá se například pro:

* seznam produktů,
* detail produktu,
* vyhledávání produktů,
* seznam kategorií,
* detail kategorie.

Cache se invaliduje při změnách produktů nebo kategorií.

## Messaging

Projekt používá Apache Kafka pro asynchronní komunikaci mezi mikroslužbami.

Kafka je využita při potvrzení objednávky. Po vytvoření objednávky se pouze uloží objednávka se stavem `CREATED`. Skladové množství se zatím nemění. Po potvrzení objednávky (`CONFIRMED`) služba `bagService` publikuje událost do topicu `order-created`. Tuto událost přijímá `productService`, který podle položek objednávky sníží skladové zásoby produktu.

### Implementace

* `bagService` obsahuje `OrderEventProducer`
* `productService` obsahuje `OrderEventConsumer`
* `userService` obsahuje `OrderEventConsumer`
* Kafka topic: `order-created`

### Tok zpracování

```text
Customer creates order
        ↓
Order status = CREATED
        ↓
Customer confirms order
        ↓
bagService sends Kafka event
        ↓
productService receives event
        ↓
productService decreases stock quantity
```

> **Poznámka k pořadí událostí:** Kafka zpráva se odesílá **výhradně při potvrzení objednávky** (přechod `CREATED → CONFIRMED`, metoda `OrderService.confirmOrder`). Samotné vytvoření objednávky (`POST /bagService/rest/orders`, metoda `OrderService.createOrderFromBag`) žádnou Kafka událost nepublikuje – pouze uloží objednávku se stavem `CREATED` a vyprázdní košík. Skladové množství se tedy snižuje až v okamžiku potvrzení objednávky, nikoli při jejím vytvoření.

Kafka je nasazena pomocí Strimzi v Kubernetes.

Konfigurace se nachází v:

```text
infra/kafka/kafka.yml
infra/kafka/topics.yml
```


## API Gateway

Projekt obsahuje `apiGateway`, který slouží jako centrální vstupní bod do systému.

Gateway směruje requesty na:

* `productService`,
* `bagService`,
* `userService`.

Součástí gateway je také logging filter/interceptor pro logování příchozích requestů.

## Load balancing / Discovery

Projekt využívá Eureka Discovery Server a Spring Cloud LoadBalancer.

Mikroslužby se registrují do Eureka serveru.
API Gateway využívá service discovery a směruje požadavky pomocí service names.

Aktuální stav:

* existuje samostatný modul `discoveryServer`,
* služby obsahují dependency pro Eureka client,
* `apiGateway` obsahuje dependency pro Spring Cloud LoadBalancer.

## Elasticsearch / ELK

Projekt obsahuje základní ELK stack konfiguraci:

- Elasticsearch
- Logstash
- Kibana
- Filebeat

ELK stack slouží ke sběru a analýze logů mikroslužeb.

## Security

Systém používá Spring Security a Basic Authentication.

### Aktuální stav

* `userService` používá Basic Authentication pro přihlášení uživatele,
* `productService` používá Basic Authentication pro administrátorské operace,
* `bagService` používá zjednodušenou identifikaci zákazníka pomocí hlavičky `X-Customer-Id`,
* role uživatelů jsou reprezentovány pomocí enumu `Role`.

### Administrátor

Administrátorský účet je vytvářen přímo v databázi a používá se pro správu produktů, kategorií, cen a skladových položek.

### Analýza: JWT pro produkční nasazení

Pro reálné produkční nasazení by bylo vhodné nahradit současnou kombinaci Basic Authentication a hlavičky `X-Customer-Id` jednotným řešením pomocí **JWT (JSON Web Token)**. JWT by v produkčním prostředí přineslo zejména:

* **centralizovanou autentizaci** – ověření identity uživatele by probíhalo na jednom místě (např. v `userService` nebo na úrovni API Gateway) a ostatní mikroslužby by token pouze validovaly,
* **přenos rolí uživatele mezi mikroslužbami** – role (`ADMIN` / `CUSTOMER`) by byla součástí obsahu (claims) tokenu, takže by ji nebylo nutné znovu zjišťovat dotazem do `userService`,
* **stateless autorizaci** – server by nemusel udržovat stav přihlášení (session), což zjednodušuje horizontální škálování jednotlivých služeb,
* **snazší integraci s API Gateway** – `apiGateway` by mohla ověřovat platnost tokenu a předávat identitu uživatele dál pomocí HTTP hlaviček, případně by mohla fungovat jako jediné místo, kde se token vydává/ověřuje.

**V tomto projektu je JWT záměrně nepoužito.** Záměrně byla zachována omezení v podobě:

* HTTP Basic Authentication,
* hlavičky `X-Customer-Id` pro identifikaci zákazníka v `bagService`,

## REST API

Aplikace používá REST komunikaci mezi klientem a backendem i mezi mikroslužbami.

Příklady endpointů:

### Product service

* `GET /product-service/rest/products`
* `GET /product-service/rest/products/{id}`
* `POST /product-service/rest/products`
* `PUT /product-service/rest/products/{id}`
* `DELETE /product-service/rest/products/{id}`
* `GET /product-service/rest/products/{productId}/prices`
* `GET /product-service/rest/products/{productId}/stock`
* `GET /product-service/rest/categories`

### Bag service

* GET /bagService/rest/bag
* POST /bagService/rest/bag/items
* PUT /bagService/rest/bag/items/{productId}
* DELETE /bagService/rest/bag/items/{productId}
* DELETE /bagService/rest/bag
* POST /bagService/rest/orders
* GET /bagService/rest/orders
* GET /bagService/rest/orders/{id}
* POST /bagService/rest/orders/{id}/confirmation
* POST /bagService/rest/orders/{id}/cancellation
* POST /bagService/rest/payments
* GET /bagService/rest/payments/order/{orderId}

### User service

* `POST /user-service/rest/users/register`
* `GET /user-service/rest/users/current`
* `GET /user-service/rest/users/current/wishlist`
* `POST /user-service/rest/users/current/wishlist/{productId}`
* `DELETE /user-service/rest/users/current/wishlist/{productId}`

## Hlavní funkcionalita

### Nepřihlášený uživatel

* zobrazení produktů,
* zobrazení detailu produktu,
* vyhledávání a filtrování produktů.

### Přihlášený zákazník

* správa vlastního účtu,
* správa wishlistu,
* přidání produktu do košíku,
* změna množství produktu v košíku,
* odstranění produktu z košíku,
* vytvoření objednávky,
* potvrzení / zrušení objednávky,
* provedení platby.

### Administrátor

* vytvoření produktu,
* úprava produktu,
* odstranění produktu,
* vytvoření a úprava kategorií,
* správa cen,
* správa skladových položek.

## Use cases

Detailní use case diagramy jsou zpracovány v projektové dokumentaci [`NSS_doc.pdf`](./NSS_doc.pdf).
V README uvádíme hlavní netriviální use cases, které odpovídají finální implementaci systému.

| UC | Název | Aktér | Popis |
|---|---|---|---|
| UC1 | Vytvoření objednávky z košíku s validací produktu | Zákazník | Systém při vytváření objednávky ověří existenci produktu, dostupnost skladového množství a uloží aktuální cenu produktu jako snapshot do objednávky. |
| UC2 | Výpočet finální ceny objednávky | Zákazník | Cena objednávky se počítá z jednotlivých položek objednávky podle množství a aktuálních cen získaných z `productService`. |
| UC3 | Platba objednávky různými platebními metodami | Zákazník | Uživatel může zaplatit potvrzenou objednávku různými způsoby. Logika platby je řešena pomocí Strategy patternu. |
| UC4 | Správa cen produktu včetně sale ceny | Administrátor | Administrátor může spravovat ceny produktů, včetně informace, zda je cena akční/sale. |
| UC5 | Kontrola skladové dostupnosti produktu | Zákazník / Systém | Při práci s košíkem a objednávkou systém kontroluje, zda je požadované množství produktu dostupné skladem. |
| UC6 | Cache katalogu produktů | Systém | Často používaná data o produktech a kategoriích jsou cachována pomocí Hazelcastu pro snížení zátěže databáze. |
| UC7 | Směrování requestů přes API Gateway | Klient / Systém | Klient komunikuje přes API Gateway, která přeposílá požadavky na odpovídající mikroslužby a loguje příchozí requesty. |
| UC8 | Správa wishlistu uživatele | Zákazník | Přihlášený uživatel může spravovat seznam oblíbených produktů nezávisle na košíku. |


## Návrhové vzory

Projekt používá několik návrhových vzorů.

### 1. Strategy Pattern

Použito v `bagService` pro platební metody.

Umístění:

* `PaymentStrategy`
* `CardPaymentStrategy`
* `BankTransferPaymentStrategy`
* `CashOnDeliveryPaymentStrategy`

Každá platební metoda má vlastní implementaci platebního algoritmu.

### 2. Factory Pattern

Použito v `PaymentStrategyFactory`.

Factory vybírá správnou platební strategii podle typu platby (`PaymentMethod`).

### 3. Builder Pattern

Použito při vytváření objednávky.

Umístění:

* `Order`
* `Order.builder()`

Builder pomáhá vytvořit objekt objednávky čitelněji a bezpečněji bez dlouhých řetězců setterů.

### 4. DAO / Repository Pattern

Použito pro práci s databází.

Příklady:

* `ProductDao`
* `CategoryDao`
* `BagDao`
* `OrderDao`
* `UserDao`

DAO vrstvy oddělují business logiku od přístupu k databázi.

### 5. DTO Mapper Pattern

Použito pro oddělení interních entit od dat posílaných přes REST API.

Příklady:

* `ProductDtoMapper`
* `CategoryDtoMapper`
* `OrderDtoMapper`
* `UserDtoMapper`
* `PaymentDtoMapper`

Mapování je řešeno pomocí MapStruct.

### 6. API Gateway Pattern

Použito v modulu `apiGateway`.

Gateway funguje jako centrální vstupní bod a přeposílá requesty do odpovídajících mikroslužeb.

### 7. Interceptor / Filter Pattern

Použito v `apiGateway` pro logování requestů.

Umístění:

* `LoggerInterceptor`

## Inicializační postup

### Požadavky

* Java 25
* Maven
* PostgreSQL
* Docker / Docker Compose
* Kubernetes (Minikube nebo Docker Desktop Kubernetes)
* Apache Kafka (Strimzi)

### Spuštění Kafka

```bash
kubectl create namespace kafka

kubectl create -f https://strimzi.io/install/latest?namespace=kafka -n kafka

kubectl apply -f infra/kafka/kafka.yml

kubectl apply -f infra/kafka/topics.yml
```

Ověření spuštění:

```bash
kubectl get pods -n kafka
```

Pro lokální testování je potřeba otevřít port-forward:

```bash
kubectl port-forward -n kafka service/kafka-cluster-kafka-pool-plain-0 9092:9092
```

### Spuštění služeb

Doporučené pořadí spuštění:

1. PostgreSQL
2. Kafka
3. discoveryServer
4. productService
5. userService
6. bagService
7. apiGateway

Příklad spuštění služby:

```bash
cd productService
./mvnw spring-boot:run
```

Na Windows:

```bash
mvnw.cmd spring-boot:run
```

Stejný postup lze použít i pro ostatní služby.

### Výchozí přístupové údaje a testovací data

Projekt neobsahuje žádný samostatný SQL inicializační skript pro naplnění databáze – databázové schéma se vytváří/aktualizuje automaticky pomocí Hibernate (`spring.jpa.hibernate.ddl-auto=update`) při startu jednotlivých služeb.

* **Administrátor** je k dispozici okamžitě po startu služby – jde o in-memory uživatele definovaného v `SecurityConfig`:
    * uživatelské jméno: `admin`
    * heslo: `admin123`
    * tento účet lze použít přímo pro HTTP Basic Authentication na administrátorských endpointech (`POST`/`PUT`/`DELETE` na `/rest/products`, `/rest/categories`, `/rest/products/*/prices`, `/rest/products/*/stock`, `/rest/stock-items`).
* **Zákaznický účet** žádný výchozí/testovací neexistuje – nového uživatele je nutné vytvořit zavoláním `POST /user-service/rest/users/register`.
* **Produkty, kategorie, ceny a sklad** se v databázi po prvním startu nenachází žádné – je nutné je vytvořit přes REST API `productService` (přihlášen jako `admin`).

## Popis vnitřní implementace mikroslužeb

### ProductService

Katalog produktů je v `productService` organizován do několika provázaných entit: `Product`, `Category`, `Price`, `Rating` a `StockItem`. Produkt patří do kategorie, může mít více cenových záznamů v čase (z nich je vždy aktuální/aktivní cena rozpoznána podle platnosti a příznaku `sale`) a více skladových položek (např. podle různých lokací skladu).

Čtecí operace (seznam produktů, detail produktu, vyhledávání, seznam/detail kategorií) jsou cachovány pomocí **Hazelcastu**, aby se zbytečně nezatěžovala databáze při opakovaných dotazech. Cache je nakonfigurována v `hazelcast.yaml`:

```yaml
hazelcast:
  network:
    join:
      multicast:
        enabled: true
  map:
    products:
      time-to-live-seconds: 300
    categories:
      time-to-live-seconds: 300
```

Cachování je v service vrstvě realizováno anotacemi `@Cacheable` a `@CacheEvict`. Příklad z `ProductService`:

```java
@Cacheable(value = "products")
@Transactional(readOnly = true)
public List<Product> findAllProducts(){
    return productDao.findAll();
}

@Cacheable(value = "product", key = "#id")
@Transactional(readOnly = true)
public Product findProductById(Integer id) {
    //...
    return product;
}

@CacheEvict(value = {"products", "product"}, allEntries = true)
@Transactional
public Product createProduct(Product product) {
    //...

    productDao.persist(product);
    return product;
}
```

Při jakékoliv operaci, která produkt nebo kategorii vytváří,
upravuje nebo maže, je příslušná cache (`products`/`product`, případně i `categories`/`category`) invalidována pomocí `@CacheEvict(allEntries = true)`,
aby dotazy nevracely zastaralá data.

### BagService

`BagService` řeší životní cyklus nákupního košíku (`Bag`):

1. **Vytvoření/získání košíku** – `getUserBag(customerId)` vrátí existující košík zákazníka, případně jej (`createBag`) vytvoří.
2. **Přidání produktu do košíku** – `addProductToBag` nejprve přes `ProductClient` ověří, že produkt existuje a je dostupný skladem v požadovaném množství, a teprve poté jej do košíku přidá (nebo navýší množství, pokud už v košíku je).
3. **Úprava množství / odstranění položky** – `updateProductQuantityInBag` a `deleteProductFromBag` upravují obsah košíku, opět s validací skladu přes `productService`.
4. **Vyprázdnění košíku** – `clearBag`, volá se i automaticky po vytvoření objednávky z košíku.

Přechod z košíku na objednávku probíhá v `OrderService.createOrderFromBag`: pro každou položku košíku se znovu ověří existence produktu a dostupnost skladu, aktuální cena produktu se získá přes `ProductClient.getCurrentPrice` a uloží se jako snapshot do `OrderItem` (cena objednávky se tak nezmění, ani když se později změní ceník v `productService`). Výsledná objednávka se sestaví pomocí `Order.builder()` se stavem `CREATED` a košík se následně vyprázdní.

Ověřování dostupnosti skladu probíhá vždy přes REST volání do `productService`, konkrétně třídou `ProductClient`:

```java
public void validateStock(Integer productId, int amount) {
    StockItemResponse[] stockItems = restTemplate.getForObject(
            productServiceUrl + "/rest/products/" + productId + "/stock",
            StockItemResponse[].class
    );

    int totalStock = stockItems == null ? 0 :
            Arrays.stream(stockItems)
                    .mapToInt(item -> item.quantity() == null ? 0 : item.quantity())
                    .sum();

    if (totalStock < amount) {
        throw new ValidationException("Not enough stock for product " + productId);
    }
}
```

#### Platební logika

Výběr konkrétní platební logiky řeší `PaymentStrategyFactory`, která podle hodnoty enumu `PaymentMethod` (`CARD`, `BANK_TRANSFER`, `CASH_ON_DELIVERY`) vrátí odpovídající implementaci rozhraní `PaymentStrategy`:

```java
public PaymentStrategy getStrategy(PaymentMethod method) {
    return switch (method) {
        case CARD -> card;
        case BANK_TRANSFER -> bankTransfer;
        case CASH_ON_DELIVERY -> cod;
    };
}
```

Každá implementace `PaymentStrategy` je simulovaná platba – žádná z nich nekomunikuje s reálnou platební bránou,
pouze vypočítá finální částku a vytvoří záznam `Payment`. Příklad implementace pro platbu kartou, kde se vypočítá výsledná částka a jako čas platby se uloží `LocalDateTime.now()`:

```java
@Override
public Payment processPayment(BigDecimal baseAmount) {
    Payment payment = new Payment();
    payment.setAmount(calculateFinalAmount(baseAmount));
    payment.setPaymentMethod(PaymentMethod.CARD);
    payment.setPaidAt(LocalDateTime.now());
    payment.setTransactionReference("CARD-" + System.currentTimeMillis());
    return payment;
}

@Override
public BigDecimal calculateFinalAmount(BigDecimal baseAmount) {
    return baseAmount;
}
```

(Ostatní strategie, např. bankovní převod nebo dobírka, mohou k základní částce přičítat poplatek navíc – princip výpočtu a uložení `paidAt` je ale stejný.)

### UserService

`userService` v aktuální implementaci pracuje s **jedinou entitou `User`** (nikoliv s hierarchií tříd `User`/`Customer`/`Administrator`). Role uživatele je řešena jednoduše pomocí pole `role` typu enum `Role { ADMIN, CUSTOMER }` na entitě `User`:

```java
@Enumerated(EnumType.STRING)
@Column(name = "role", nullable = false)
private Role role;
```

Wishlist je řešen jednoduše: `wishlistProductIds` je `List<Integer>` (seznam identifikátorů produktů) namapovaný přes JPA `@ElementCollection` do samostatné tabulky:

```java
@ElementCollection
@CollectionTable(
        name = "user_wishlist",
        joinColumns = @JoinColumn(name = "user_id")
)
@Column(name = "product_id")
private List<Integer> wishlistProductIds = new ArrayList<>();
```

Tímto přístupem se záměrně vyhýbáme zavádění entity `Product` (která patří do `productService`) do databázového modelu `userService` – `userService` si pamatuje pouze cizí identifikátory produktů, samotná data o produktu se v případě potřeby dotahují přes REST z `productService`.

## Stav projektu

Hotovo:

* microservice architektura,
* REST API,
* PostgreSQL databáze,
* product service,
* bag/order/payment service,
* user service,
* API Gateway,
* cache pomocí Hazelcast,
* základní security,
* interceptor/filter pro logování requestů,
* minimálně 5 návrhových vzorů,
* use cases pro tým,
* REST komunikace mezi `bagService` a `productService` pro validaci produktu, skladu a ceny,
* Kafka messaging
* Eureka Discovery Server
* Spring Cloud LoadBalancer
* Elasticsearch / ELK stack

## Členové týmu

* Anhelina Kerestii
* Veronika Mykhailova
* Yelyzaveta Bila