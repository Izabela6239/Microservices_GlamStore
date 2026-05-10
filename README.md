# GlamStore - Aplicatie pe microservicii pentru lant de magazine cosmetice

GlamStore este o aplicatie software pentru gestiunea unui lant de magazine cu produse cosmetice. Implementarea este impartita in microservicii independente, conectate printr-un API Gateway si consumate de o interfata React.

## Structura proiectului

```text
cosmetics_store_project/
  api_gateway/
  identity_microservice/
  catalog_microservice/
  inventory_microservice/
  sales_microservice/
  cosmetics_frontend/
```

Aplicatia contine 4 microservicii principale, un gateway si o interfata web:

- `identity_microservice` - autentificare, utilizatori si roluri.
- `catalog_microservice` - catalogul produselor cosmetice si imaginile asociate.
- `inventory_microservice` - magazine, stocuri si disponibilitatea produselor in magazine.
- `sales_microservice` - vanzari, cos de produse si snapshot al produselor vandute.
- `api_gateway` - punct unic de intrare pentru frontend si propagarea informatiilor din JWT.
- `cosmetics_frontend` - interfata React pentru client, angajat, manager si administrator.

## Arhitectura generala

Proiectul foloseste o abordare de tip Clean Architecture. Domeniul este separat de infrastructura si persistenta:

- modelul de domeniu contine clasele folosite in logica aplicatiei;
- domeniul expune contracte/interfete pentru acces la date;
- infrastructura contine entitatile JPA, repository-urile Spring Data si adaptoarele care implementeaza contractele domeniului;
- controller-ele expun endpoint-uri REST si lucreaza cu DTO-uri, nu direct cu entitatile de persistenta.

Baza de date folosita este MySQL. Fiecare microserviciu are propria baza de date logica si propriile tabele. Referintele intre microservicii sunt logice, prin ID-uri, nu prin chei straine intre baze de date diferite.

## Roluri

Aplicatia foloseste urmatoarele roluri:

- `CLIENT` - poate vizualiza catalogul public si disponibilitatea produselor in magazine.
- `ANGAJAT` - poate lucra cu produsele si stocurile magazinului la care este asignat si poate realiza vanzari.
- `MANAGER` - poate administra catalogul, produsele si magazinele.
- `ADMIN` - poate administra utilizatorii.

Rolul si magazinul angajatului sunt primite prin token-ul JWT emis de microserviciul de identitate. Gateway-ul extrage aceste informatii si le transmite mai departe catre microservicii prin headere.

## API Gateway

Proiect: `api_gateway`

Port implicit: `8080`

Gateway-ul este punctul unic accesat de frontend. El directioneaza cererile astfel:

- `/api/auth/**` si `/api/users/**` catre `identity_microservice`, port `8081`.
- `/api/catalog/**` si `/api/manager/catalog/**` catre `catalog_microservice`, port `8082`.
- `/api/inventory/**`, `/api/manager/inventory/**` si `/internal/inventory/**` catre `inventory_microservice`, port `8083`.
- `/api/sales/**` catre `sales_microservice`, port `8084`.

Gateway-ul valideaza JWT-ul si propaga catre microservicii:

- `X-Authenticated-User`
- `X-User-Role`
- `X-Store-Id`

A fost configurat CORS pentru frontend-ul React pornit local pe `localhost` sau `127.0.0.1`.

## Identity Microservice

Proiect: `identity_microservice`

Port implicit: `8081`

Responsabilitati:

- autentificarea utilizatorilor;
- generarea token-ului JWT;
- gestionarea utilizatorilor;
- gestionarea rolurilor;
- pastrarea magazinului de lucru pentru angajati.

Functionalitati principale:

- login utilizator;
- creare utilizator simplu: client, manager, administrator;
- creare angajat cu magazin de lucru;
- listare utilizatori;
- filtrare in frontend dupa rol;
- editare utilizatori;
- stergere utilizatori, cu protectie in frontend pentru contul de administrator autentificat.

Endpoint-uri importante:

```text
POST /api/auth/login
POST /api/users/register
POST /api/users/register-employee
GET  /api/users/all
PUT  /api/users/simple/{id}
PUT  /api/users/employees/{id}
DELETE /api/users/{id}
```

## Catalog Microservice

Proiect: `catalog_microservice`

Port implicit: `8082`

Responsabilitati:

- gestionarea produselor cosmetice;
- gestionarea imaginilor produselor;
- cautare, filtrare si sortare produse;
- expunerea catalogului public.

Persistenta este separata de domeniu. Domeniul foloseste modele precum `ProdusCosmetic` si `ImagineProdus`, iar infrastructura foloseste entitati JPA pentru tabelele MySQL.

Tabele principale:

```text
produse_cosmetice
imagini_produs
```

Imaginile nu sunt stocate fizic in baza de date. In tabela se salveaza doar URL-ul imaginii de pe internet si descrierea alternativa.

Functionalitati principale:

- listarea produselor cosmetice;
- sortare dupa denumire si pret;
- filtrare dupa denumire, producator si pret;
- cautare produs dupa denumire;
- cautare produse dupa producator;
- creare produs de catre manager;
- editare produs de catre manager;
- stergere produs de catre manager;
- salvare URL imagine pentru produs.

Endpoint-uri importante:

```text
GET    /api/catalog/produse
GET    /api/catalog/produse/{id}
GET    /api/catalog/produse/cautare/denumire
GET    /api/catalog/produse/cautare/producator
POST   /api/manager/catalog/produse
PUT    /api/manager/catalog/produse/{id}
DELETE /api/manager/catalog/produse/{id}
GET    /api/manager/catalog/produse/{idProdus}/imagini
POST   /api/manager/catalog/produse/{idProdus}/imagini
PUT    /api/manager/catalog/produse/{idProdus}/imagini/{idImagine}
DELETE /api/manager/catalog/produse/{idProdus}/imagini/{idImagine}
```

## Inventory Microservice

Proiect: `inventory_microservice`

Port implicit: `8083`

Responsabilitati:

- gestionarea magazinelor;
- gestionarea stocurilor;
- asocierea produselor din catalog cu magazinele;
- verificarea disponibilitatii produselor;
- furnizarea produselor disponibile intr-un magazin.

Acest microserviciu nu pastreaza informatiile complete despre produs. El pastreaza doar `id_produs`, care reprezinta referinta logica spre Catalog. Pentru afisare, cere detaliile produsului din `catalog_microservice`.

Tabele principale:

```text
magazine
stocuri
```

Functionalitati principale:

- listare magazine;
- adaugare magazin de catre manager;
- actualizare magazin de catre manager;
- stergere magazin de catre manager;
- listare produse disponibile intr-un magazin;
- listare magazine in care exista un anumit produs;
- actualizare stoc pentru angajat;
- pentru angajat, operatiile se limiteaza la magazinul din JWT;
- endpoint-uri interne pentru Sales, folosite la verificarea si decrementarea stocului.

Endpoint-uri importante:

```text
GET   /api/inventory/public/magazine
GET   /api/inventory/public/magazine/{idMagazin}/produse
GET   /api/inventory/public/produse/{idProdus}/magazine
GET   /api/inventory/magazine/{idMagazin}/produse/{idProdus}/stoc
PUT   /api/inventory/magazine/{idMagazin}/stocuri
POST  /api/manager/inventory/magazine
PUT   /api/manager/inventory/magazine/{id}
DELETE /api/manager/inventory/magazine/{id}
GET   /internal/inventory/magazine/{idMagazin}/produse/{idProdus}/disponibilitate
PATCH /internal/inventory/magazine/{idMagazin}/stocuri/decrementare
```

## Sales Microservice

Proiect: `sales_microservice`

Port implicit: `8084`

Responsabilitati:

- realizarea vanzarilor;
- verificarea disponibilitatii produselor prin Inventory;
- decrementarea stocului dupa vanzare;
- pastrarea istoricului vanzarilor;
- pastrarea unui snapshot al produselor vandute.

Acest microserviciu nu modifica direct catalogul si nu duplica tabela de produse. Pentru fiecare produs vandut se salveaza un snapshot cu informatiile de la momentul vanzarii. Astfel, daca pretul sau denumirea produsului se modifica ulterior in catalog, istoricul vanzarii ramane corect.

Tabele principale:

```text
vanzari
iteme_vanzare
```

In `iteme_vanzare` se salveaza:

- `id_produs` ca referinta logica spre Catalog;
- `denumire_snapshot`;
- `pret_snapshot`;
- `cantitate`;
- `subtotal`.

Functionalitati principale:

- checkout vanzare;
- verificare stoc in Inventory;
- preluare produs din Catalog pentru snapshot;
- decrementare stoc dupa vanzare;
- listare vanzari pentru un magazin;
- vizualizare detalii vanzare.

Endpoint-uri importante:

```text
POST /api/sales/checkout
GET  /api/sales/{idVanzare}
GET  /api/sales/magazine/{idMagazin}
GET  /api/sales?start={dataStart}&end={dataEnd}
```

## Frontend React

Proiect: `cosmetics_frontend`

Tehnologii:

- React;
- Vite;
- CSS simplu, fara framework extern.

Frontend-ul comunica doar cu gateway-ul, la:

```text
http://localhost:8080
```

Interfata contine pagina de login si afiseaza functionalitati diferite in functie de rolul utilizatorului autentificat.

### Client

Clientul poate:

- vedea catalogul public;
- vedea imaginile produselor;
- cauta si filtra produse;
- vedea magazinele in care un produs este disponibil.

### Angajat

Angajatul poate:

- vedea lista principala cu produsele din magazinul in care lucreaza;
- filtra produsele din magazin dupa denumire, producator, disponibilitate si pret;
- cauta un produs in magazinul propriu;
- daca produsul nu este disponibil in magazinul sau, vede lista magazinelor in care produsul exista;
- actualiza stocul doar pentru produsele din magazinul sau;
- realiza vanzari doar pentru produsele disponibile in magazinul sau;
- vedea stocul produsului selectat pentru vanzare;
- vedea istoricul vanzarilor magazinului sau.

### Manager

Managerul poate:

- vedea catalogul;
- adauga produse in catalog;
- selecta magazinul in care se adauga produsul;
- seta cantitatea initiala in stoc;
- edita produse;
- sterge produse;
- adauga magazine;
- sterge magazine;
- edita magazine.

Pentru manager nu apare caseta separata de adaugare imagine. URL-ul imaginii se introduce direct in formularul produsului.

### Administrator

Administratorul poate:

- vedea lista tuturor utilizatorilor;
- filtra utilizatorii dupa rol;
- crea utilizatori;
- edita utilizatori;
- sterge utilizatori;
- edita inclusiv contul propriu;
- nu poate sterge contul cu care este autentificat.

## Validari si imagini in frontend

La adaugarea sau editarea produselor, frontend-ul valideaza:

- denumirea produsului;
- producatorul;
- pretul de achizitie;
- pretul de vanzare;
- cantitatea initiala;
- formatul URL-ului pentru imagine.

Daca un camp este invalid, mesajul de eroare se afiseaza direct in formular.

Daca URL-ul imaginii este corect ca format, dar browserul nu o poate incarca, se foloseste automat fallback-ul:

```text
https://media.tenor.com/La8Sp--h8WUAAAAe/restock-restocking.png
```

## Baze de date

Aplicatia foloseste MySQL. Fiecare microserviciu are propria baza de date, de exemplu:

```text
identity_db
catalog_db
inventory_db
sales_db
```

Configurarea conexiunii se afla in fiecare proiect Spring Boot, in `src/main/resources/application.properties`.

## Observatii despre consistenta datelor

Microserviciile sunt decuplate. Catalogul detine informatiile produselor, Inventory detine stocurile si magazinele, iar Sales detine istoricul vanzarilor.

La vanzare, Sales:

1. verifica produsul in Catalog;
2. verifica disponibilitatea in Inventory;
3. salveaza vanzarea cu snapshot al produsului;
4. cere Inventory sa decrementeze stocul.

Astfel, istoricul vanzarilor ramane corect chiar daca ulterior produsul este modificat in Catalog.

## Rezumat

Implementarea respecta separarea pe bounded contexts:

- Identity pentru utilizatori si roluri;
- Catalog pentru produse si imagini;
- Inventory pentru magazine si stocuri;
- Sales pentru vanzari si snapshot-uri;
- Gateway pentru conectarea serviciilor;
- Frontend pentru accesul utilizatorilor in functie de rol.

Fiecare microserviciu are responsabilitate proprie, persistenta separata si comunicare prin API-uri REST.
