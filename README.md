<h1 align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/logo-dark.svg">
    <img src="docs/logo.svg" alt="Theasis" width="360">
  </picture>
</h1>

<p align="center">Η εργασία μου για το μάθημα: <br> <a href="https://www.iee.ihu.gr/course/1505/">Αλληλεπίδραση Ανθρώπου-Μηχανής (1505)</a><br> για το χειμερινό εξάμηνο 2026-2027.</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-800020?logo=openjdk&logoColor=white" alt="Java 17">
  <img src="https://img.shields.io/badge/JavaFX-17-800020" alt="JavaFX 17">
  <img src="https://img.shields.io/badge/Maven-wrapper-800020?logo=apachemaven&logoColor=white" alt="Maven wrapper">
  <img src="https://img.shields.io/badge/status-frontend_demo-800020" alt="Frontend demo">
</p>

___

Το Theasis είναι μια desktop εφαρμογή σε JavaFX για κράτηση θεατρικών εισιτηρίων. Διαλέγεις παράσταση και ώρα, και μετά θέσεις πάνω σε μια όμορφη κάτοψη της αίθουσας. Εκεί σου προτείνονται θέσεις ανάλογα με το αν μετράει περισσότερο για σένα η τιμή ή η εμπειρία.

> [!IMPORTANT] 
> Πρόκειται για demo και είναι επικεντρωμένη μόνο στο frontend, που είναι το θέμα του μαθήματος. Δεν υπάρχει backend και σύνδεση με database, όλα τα δεδομένα είναι dummy data και τα περισσότερα πλην των τίτλων, thumbnails και περιγραφών των παραστάσεων είναι φτιαγμένα μέσω LLMs.

<a href="docs/demo.mp4"><img src="docs/demo.webp" alt="Demo της εφαρμογής" width="700"></a>

## 🎭 Το βασικό user journey:
> [!TIP]
> Με ένα κλικ στον λογαριασμό, στην οθόνη σύνδεσης, τα πεδία συμπληρώνονται αυτόματα.

| # | Βήμα | Τι κάνεις | Οθόνη (FXML) |
|:-:|---|---|---|
| 1 | **Σύνδεση** | Μπαίνεις με έναν demo λογαριασμό | [`login.fxml`](src/main/resources/tech/andreaskapsalis/theasis/views/login.fxml) |
| 2 | **Αναζήτηση** | Ψάχνεις με τίτλο, είδος ή τιμή, ή διαλέγεις την προτεινόμενη | [`homepage.fxml`](src/main/resources/tech/andreaskapsalis/theasis/views/homepage.fxml) |
| 3 | **Ημέρα & ώρα** | Βλέπεις διαθέσιμες θέσεις και τιμές ανά ζώνη | [`details.fxml`](src/main/resources/tech/andreaskapsalis/theasis/views/details.fxml) |
| 4 | **Θέσεις** | Διαλέγεις 1 έως 4, μόνος σου ή από τις προτάσεις | [`seatmap.fxml`](src/main/resources/tech/andreaskapsalis/theasis/views/seatmap.fxml) |
| 5 | **Πληρωμή** | Βάζεις στοιχεία και διαλέγεις κάρτα, PayPal ή ταμείο | [`checkout.fxml`](src/main/resources/tech/andreaskapsalis/theasis/views/checkout.fxml) |
| 6 | **Επιβεβαίωση** | Βλέπεις ένα εισιτήριο για κάθε θέση | [`confirmation.fxml`](src/main/resources/tech/andreaskapsalis/theasis/views/confirmation.fxml) |

## 🚀 Εκτέλεση:

- Χρειάζεται **JDK 17** ή νεότερο.
- Δεν χρειάζεται Maven εγκεταστημένο.

```bash
# Windows
.\mvnw.cmd clean javafx:run

# Linux / macOS
./mvnw clean javafx:run
```

Για τρέξιμο σε IDE, τρέξε την κλάση `Launcher`, με working directory το root του project.

### 👤 Demo λογαριασμοί:

| Χρήστης | Email                 | Κωδικός       | Προφίλ  | Αγαπημένο είδος |
| ------- | --------------------- | ------------- | ------- | --------------- |
| Χρήστος | `xrhstos21@gmail.com` | `passworD123` | Budget  | Κωμωδία         |
| Μαρία   | `maria51@gmail.com`   | `Pass5123`    | Premium | Δράμα           |

## 💺 Αλγόριθμος προτάσεων θέσεων:

Η ιδέα είναι η εξής: κάθε ελεύθερη θέση παίρνει βαθμό σε τρία πράγματα: **τιμή**, **ορατότητα** και **άνεση**. Το προφίλ σου καθορίζει πόσο μετράει το καθένα.

| Προφίλ  | Πρόταση                         | Δίπλα-δίπλα | Τιμή | Ορατότητα | Άνεση |
| ------- | ------------------------------- | :---------: | ---: | --------: | ----: |
| Budget  | Οικονομικότερες διπλανές θέσεις |     ναι     |  70% |       20% |   10% |
| Budget  | Διπλανές θέσεις με καλύτερη θέα |     ναι     |  40% |       50% |   10% |
| Budget  | Οικονομικότερες ισορροπημένες   |     όχι     |  70% |       20% |   10% |
| Premium | Κορυφαίες διπλανές θέσεις       |     ναι     |  10% |       50% |   40% |
| Premium | Κορυφαία ορατότητα & άνεση      |     όχι     |  10% |       50% |   40% |
| Premium | Ισορροπημένη επιλογή            |     όχι     |  30% |       40% |   30% |

- «Δίπλα-δίπλα» σημαίνει συνεχόμενες θέσεις στην ίδια σειρά. Με 4 εισιτήρια μετράει και το 2+2 σε διαδοχικές σειρές, που παίρνει και ένα μικρό μπόνους.
- Στην ίδια συνολική τιμή, θέσεις που δεν τις χωρίζει ο διάδρομος (ανάμεσα στην 5 και την 6) προτιμούνται πάντα από θέσεις που τις χωρίζει, ακόμα κι αν οι δεύτερες έχουν καλύτερο βαθμό.

Αν θέλεις να δεις τον κώδικα, όλη η λογική βρίσκεται στο [`SeatSuggester.java`](src/main/java/tech/andreaskapsalis/theasis/app/seatmap/SeatSuggester.java).

## 🗂️ Δομή του project:

```
src/main/java/tech/andreaskapsalis/theasis/
├── app/            εκκίνηση και εναλλαγή οθονών
│   ├── seatmap/    χάρτης θέσεων (σχεδίαση, γεωμετρία) και προτάσεις
│   └── utils/      ρυθμίσεις, session, validation φορμών, βοηθητικά UI
├── controllers/    controllers των οθονών και του header
└── data/           models και φόρτωση των YAML

src/main/resources/tech/andreaskapsalis/theasis/
├── views/          οθόνες σε FXML
├── styles/         CSS (ένα κοινό και ένα ανά οθόνη)
├── data/           παραστάσεις, θέσεις, ζώνες, χρήστες
└── images/         thumbnails, avatars, εικονίδια
```

**Φτιαγμένο με:** Java 17, JavaFX 17, SnakeYAML, Ikonli (Font Awesome 5), Lombok και Spotless/Palantir-Java-Format.

## 🚧 Τι δεν κάνει:
- **Δεν κάνει πραγματική χρέωση**
- **Δεν στέλνει email στο confirmation**
- **Δεν αποθηκεύει τις κρατήσεις**
- **Δεν κάνει hash τους κωδικούς**

Τα μόνα που κρατάει ως user preferences είναι ο τελευταίος συνδεδεμένος χρήστης και το τηλέφωνο της τελευταίας κράτησης. Τα κρατάει σε ένα τοπικό `config.properties` (εκτός git), μέχρι να κάνεις αποσύνδεση.
