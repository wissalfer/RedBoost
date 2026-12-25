# Suivi du chiffre d'affaires

Mini-application qui présente le chiffre d'affaires (CA) de six entrepreneurs au démarrage, à mi-parcours et à la fin d'un programme, et calcule leur évolution, individuelle et collective. Montants en dinars tunisiens (TND).

| Mobile (360 px) | Ordinateur |
| --- | --- |
| <img src="docs/captures/mobile-360.png" width="240" alt="Vue mobile en cartes"> | <img src="docs/captures/ordinateur.png" width="560" alt="Vue ordinateur en tableau"> |

## Lancer le projet

Prérequis : Java 17 ou plus, Node.js 22.22.3+, 24.15+ ou 26+ (exigé par Angular 22). Maven n'est pas à installer, le wrapper est fourni.

**1. API**, sur http://localhost:8081/api/suivi

```bash
cd backend
./mvnw spring-boot:run        # Windows : .\mvnw.cmd spring-boot:run
```

**2. Interface**, dans un second terminal, sur http://localhost:4200

```bash
cd frontend
npm install
npm start
```

**Tests**

```bash
cd backend && ./mvnw test     # Windows : .\mvnw.cmd test
cd frontend && npx ng test --watch=false
```

## Résultats

| Entrepreneur | Départ | Mi-parcours | Fin | Évolution départ-fin | Remarque |
| --- | ---: | ---: | ---: | ---: | --- |
| E1 | 1 200 | 1 800 | 2 600 | +116,67 % | |
| E2 | 800 | 800 | – | Non calculable | Fin manquante |
| E3 | 0 | 500 | 1 500 | +1 500 TND | Départ nul, pas de pourcentage |
| E4 | 3 000 | – | 3 600 | +20,00 % | Mi-parcours manquant |
| E5 | 500 | 450 | 400 | −20,00 % | |
| E6 | 1 000 | 1 500 | 15 000 | +1 400,00 % | Valeur de fin atypique |
| **Groupe** (E1, E3, E4, E5, E6) | 5 700 | | 23 100 | **+305,26 %** | |
| **Groupe sans E6** | 4 700 | | 8 100 | **+72,34 %** | |

L'interface arrondit à une décimale, l'API en renvoie deux.

## Choix de calcul

**Formule** : `(fin − départ) ÷ départ × 100`. Le mi-parcours est affiché et sert à repérer les anomalies, mais n'entre pas dans ce calcul.

**Évolution du groupe** : la formule est appliquée aux totaux, pas à la moyenne des pourcentages. Une moyenne donnerait le même poids à un CA de 500 et à un CA de 3 000 TND, et ne pourrait pas intégrer E3.

**Données manquantes** : elles restent `null` et ne sont jamais remplacées par 0 ni estimées.

- E2 n'a pas de mesure de fin. Il est exclu du départ *et* de la fin du groupe. Garder ses 800 TND au départ seulement ferait baisser le résultat à tort (+255,38 %).
- E4 n'a pas de mi-parcours, ce qui n'empêche pas le calcul départ-fin.

**Départ nul (E3)** : diviser par 0 est impossible, donc aucun pourcentage n'est affiché, seulement la variation en TND. Un départ à 0 est une vraie mesure : E3 reste compté dans le groupe. Sans lui, le résultat serait de +278,95 %.

**Valeur atypique (E6)** : le CA passe de 1 500 à 15 000 TND, exactement ×10, ce qui peut être un zéro de trop ou une vraie croissance. Rien ne permet de trancher, donc la valeur n'est ni corrigée ni supprimée : elle est signalée, et le résultat du groupe est affiché avec et sans E6. À titre indicatif, avec 1 500 TND à la fin, le groupe serait à +68,42 %.

**Règle de détection** : un CA multiplié ou divisé par 5 ou plus entre deux mesures connues qui se suivent est signalé. Ce seuil est un choix de ma part, à ajuster avec l'équipe du programme (`SEUIL_ATYPIQUE` dans `DetecteurAnomalies`).

## Structure

```
backend/src/main/java/com/redboost/suivi/
  controller/   point d'entrée HTTP
  service/      calcul des évolutions, détection des anomalies
  repository/   accès aux données
  model/        données d'entrée
  dto/          réponse de l'API
frontend/src/app/
  core/         modèles et accès à l'API
  features/     écrans : synthèse du groupe, liste des entrepreneurs
  shared/       formatage des montants et pourcentages
docs/captures/  captures d'écran
```

## Choix techniques

- **Spring Boot 4.2 / Java 17** : un seul endpoint, `GET /api/suivi`. Tous les calculs (`SuiviService`) et signalements (`DetecteurAnomalies`) sont faits côté serveur et se testent sans démarrer Spring.
- **`BigDecimal`** pour les montants, avec un arrondi explicite.
- **Données en mémoire** : six lignes en lecture seule ne justifient pas une base de données. `EntrepreneurRepository` isole cet accès.
- **Angular 22** : un composant par bloc d'écran et `httpResource`, qui gère le chargement, l'erreur et la nouvelle tentative.
- **Un seul tableau HTML**, présenté en cartes par le CSS sous 768 px : pas de défilement horizontal à 360 px.
- **Proxy de développement** (`proxy.conf.json`) : pas de configuration CORS nécessaire.
- **GitHub Actions** : tests du backend et du frontend à chaque push.

## Limites

- Pas de saisie, de modification ni d'import : les données sont dans le code.
- Pas d'authentification ni de configuration de production.
- Avec six entrepreneurs, un seul cas change fortement le résultat du groupe.
- La détection ne voit pas un saut à partir de 0 ou vers 0, aucun rapport n'étant calculable.
- Les durées entre les étapes ne sont pas connues : l'évolution n'est pas ramenée à une période.

## Utilisation de l'IA

J'ai utilisé un assistant d'IA générative, à partir de l'énoncé, pour produire le code, les tests, l'interface, une première version de ce README et les captures.

Vérifications faites avec l'assistant :

- résultats recalculés par un script Python indépendant du code Java, avec les mêmes valeurs ;
- 9 tests unitaires sur les calculs et les signalements, 4 tests sur l'interface ;
- affichage contrôlé à 320, 360, 768 et 1280 px, sans débordement horizontal.

Pour cette reprise, j'ai lancé les 10 tests Maven du backend avec succès (`BUILD SUCCESS`) et vérifié la configuration du frontend sur le port 4200 avec l'API sur le port 8081.
