# TP1 - Architecture logicielle

## Présentation

Ce projet Java modélise une entreprise composée de plusieurs usines. Chaque
usine possède plusieurs entrepôts. Un entrepôt contient :

- un stock ;
- un nombre d'employés.

L'application permet de :

1. construire une entreprise avec son CEO et ses usines ;
2. afficher la structure de l'entreprise ;
3. calculer la capacité totale de production.

Le projet est volontairement simple et utilise uniquement le JDK. Aucune
bibliothèque externe n'est nécessaire.

## Structure du projet

```text
TP1/
├── src/
│   ├── App.java
│   ├── Company.java
│   ├── Factory.java
│   └── Warehouse.java
├── lib/
├── bin/                 # créé après la compilation
└── README.md
```

### `Warehouse`

`Warehouse` représente un entrepôt.

Ses attributs sont privés et immuables :

- `stock` : quantité produite ou stockée ;
- `employees` : nombre d'employés.

Le constructeur reçoit ces deux valeurs. La méthode `getStock()` permet à
l'usine de récupérer le stock. La méthode `report(prefix, index)` génère la
représentation d'un entrepôt :

```text
Me1:500-50
```

Dans cet exemple :

- `M` est le préfixe du pays Maroc ;
- `e1` désigne le premier entrepôt ;
- `500` est le stock ;
- `50` est le nombre d'employés.

### `Factory`

`Factory` représente une usine située dans un pays. Elle contient une liste
immuable d'entrepôts.

Le constructeur utilise un nombre variable de chaînes de caractères. Les
valeurs doivent être fournies par paires :

```java
.factory("Maroc", "500", "50", "300", "40")
```

Cela crée deux entrepôts :

1. stock `500`, employés `50` ;
2. stock `300`, employés `40`.

Le constructeur vérifie qu'au moins une paire est fournie et que le nombre de
valeurs est pair. Les chaînes numériques sont converties en `int` avec
`Integer.parseInt`.

Les principales méthodes sont :

- `productionCapacity()` : additionne le stock de tous les entrepôts ;
- `report()` : produit le rapport de l'usine.

Le rapport d'une usine du Maroc peut être :

```text
M:<Me1:500-50,Me2:300-40>
```

Le préfixe utilisé est la première lettre du nom du pays, convertie en
majuscule.

### `Company`

`Company` représente l'entreprise. Elle contient :

- le nom du CEO ;
- une liste immuable d'usines.

La création passe par le pattern **Builder** :

```java
Company company = Company.builder()
        .ceo("Fatima Zahra")
        .factory("Maroc", "500", "50", "300", "40")
        .factory("Senegal", "400", "35")
        .build();
```

Le Builder facilite la construction progressive de l'objet et rend le code
plus lisible.

La méthode `build()` vérifie que :

- le CEO est renseigné ;
- au moins une usine est définie.

Les principales méthodes sont :

- `report()` : concatène le CEO et les rapports des usines ;
- `currentProductionCapacity()` : additionne les capacités de toutes les
  usines.

Pour le CEO `Fatima Zahra`, le nom affiché devient `FatimaZahra`, car les
espaces sont supprimés par `replace(" ", "")`.

### `App`

`App` contient la méthode `main`, point d'entrée de l'application.

Elle exécute deux tests manuels :

1. comparaison entre un rapport attendu et le rapport réellement produit ;
2. comparaison entre la capacité attendue et la capacité calculée.

## Fonctionnement global

Pour l'exemple principal :

```text
Maroc   : 500 + 300 + 200 = 1000
Senegal : 400 + 250       = 650
Total                      = 1650
```

Le rapport obtenu est :

```text
FatimaZahra:|M:<Me1:500-50,Me2:300-40,Me3:200-30>, S:<Se1:400-35,Se2:250-25>|
```

Le calcul de capacité suit cette chaîne :

```text
Company
  -> Factory.productionCapacity()
      -> Warehouse.getStock()
  -> somme des capacités des usines
```

## Compilation et exécution

Depuis le dossier racine du projet, dans PowerShell :

```powershell
New-Item -ItemType Directory -Force bin
javac -d bin src\*.java
java -cp bin App
```

En une seule commande :

```powershell
javac -d bin src\*.java; java -cp bin App
```

Si le terminal se trouve dans un autre dossier :

```powershell
cd "C:\Users\bgano\OneDrive\Dokument\DLA 2\Architecture Logicielle\TP1"
javac -d bin src\*.java; java -cp bin App
```

## Résultat attendu

La sortie doit indiquer que les deux tests sont réussis :

```text
Test réussi ? true
...
Capacité obtenue  : 1650
Test réussi ? true
```

## Règles et erreurs gérées

- Une entreprise sans CEO provoque une `IllegalStateException`.
- Une entreprise sans usine provoque une `IllegalStateException`.
- Une usine sans entrepôt ou avec un nombre impair de valeurs provoque une
  `IllegalArgumentException`.
- Une valeur de stock ou d'employés qui n'est pas numérique provoque une
  `NumberFormatException`.

## Technologies utilisées

- Java ;
- collections `List` ;
- streams Java pour les calculs et la génération des rapports ;
- pattern Builder pour construire une `Company` ;
- PowerShell pour compiler et exécuter le programme.
