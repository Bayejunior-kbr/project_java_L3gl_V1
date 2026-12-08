# BiblioJDBCL3

Application console Java de gestion de bibliotheque (JDBC pur, PostgreSQL).

## Prerequis
- Java 17+ (teste avec 25), Maven, PostgreSQL 15+

## Base de donnees
1. Creer la base : `CREATE DATABASE biblio_l3;`
2. Executer `sql/schema-postgres.sql` puis `sql/data.sql`

## Configuration
Copier `db.properties.example` vers `src/main/resources/db.properties`
et renseigner l'utilisateur et le mot de passe.

## Lancement
`mvn clean package` puis lancer la classe `Main` depuis l'IDE.

## Tests
`mvn test`