# Gestionale / ERP project

A small ERP for a sales office: it keeps track of customers, products and orders, and it has a fair way of deciding who gets the stock when there isn't enough for everyone.
I built it for my Software Engineering term paper. The paper has the full analysis and all the UML diagrams.

## How it started

Before writing any code I talked to a sales operator and asked her what actually makes her work harder. Three things came up again and again: customers who can't pay, stock that runs short and has to be shared between orders, and orders that still get handled by hand.
So that's what the program is about. Those three problems became three rules that the software enforces on its own: a **priority score** decides who is served first, a **credit limit** (the FIDO) suspends the orders of customers who owe too much, and **roles** keep the sales office, the warehouse and the administration out of each other's way.

## What it does today

Three kinds of people use it, and each sees only what they need:

- **Sales operator** (*Operatore vendite*) looks up clients, adds new ones and places orders.
- **Warehouse manager** (*Addetto di magazzino*) adds, edits and deletes products. Their screen shows each product's status (in stock, low stock, out of stock, discontinued), which the program works out from the quantities.
- **Administrator** (*Amministratore*) can do everything above and also creates user accounts.

Everyone can look at the client and product lists. Clients who can't pay show up in red.
An order can have several lines, an urgency flag, a payment method and a shipping date (three days from now by default). The shipping zone (Italy, EU or extra-EU) is worked out from the client's country. Select a client in the Sales screen and you see all their orders underneath.
Some details I care about: every screen resizes with the window, passwords are never stored in plain text, and the username of a new user is generated from their name (first name plus the first two letters of the surname, so *Alice Menozzi* becomes `aliceme`).

## The idea at the heart of it: who gets the stock?

When two orders want the same products and there isn't enough for both, the program has to choose. Every order gets a score:

> **S = 1 + K · U**

`U` is 1 if the order is urgent and 0 otherwise. 
`K` is how much weight urgency gets (1.0 for now, kept in `settings.json`). 
A client who is blacklisted or over the credit limit gets **S = 0**, whatever else is true.

Waiting orders are then served by score, highest first, and by arrival time when scores are equal. 
There is one extra rule: if an order can't be served in full, it *holds its place* on those products, so a small low-priority order can't slip in front of an urgent one. Whenever the warehouse manager changes the stock, the queue runs again and tells them how many waiting orders could be fulfilled.

An order ends up in one of three states:

- **In coda** (*waiting for stock*): not enough stock yet.
- **Confermato** (*confirmed*): stock reserved and the client is solvent. The amount is added to the client's debt.
- **Sospeso** (*suspended*): stock reserved, but the client is insolvent.

## Try it

You need JDK 23 or newer. Maven is not required; the wrapper is included.

```bash
cd GESTIONALE-master

./mvnw clean javafx:run        # Linux / macOS
.\mvnw.cmd clean javafx:run    # Windows PowerShell
```

Start it from the `GESTIONALE-master` folder, because the data files are read from and written to the folder you run it from.

**Logging in for the first time.** The first launch creates three accounts and prints their passwords **once** in the console:

```
=== PRIMO AVVIO: utenti iniziali (password mostrate UNA SOLA VOLTA) === **This is only temporary!**
aliceme      /  <password>   (Operatore vendite)
manuelame    /  <password>   (Addetto di magazzino)
giuseppeve   /  <password>   (Amministratore)
```

Copy them right away. If you lose them, close the app, delete `users.json` and start again: you get new accounts with new passwords. If you'd rather pick a username and password yourself, run `org.tesina.gestionale.DevUserTool`, a small console tool I wrote for that.

**A two-minute walkthrough**

1. Log in as the administrator, go to *Vendite*, pick a client and start a *Nuova vendita*. Order **Articolo3 × 2000** and tick *urgent*. Only 1,750 are in stock, so the order goes *in coda* with S = 2.0.
2. Log in as the warehouse manager, open *Magazzino* and raise Articolo3's available quantity to 3000. The app tells you that one waiting order has been fulfilled.
3. Back in *Vendite*, the order is now *Confermato*.

## Under the hood

It's a JavaFX app in a fairly classic MVC layout, with Maven for the build and Gson for the data.

```
GESTIONALE-master/src/main/java/org/tesina/gestionale/
├── controller/   screens, plus Navigator (switching scenes) and Ui (dialogs)
├── model/        Client, Product, Order, OrderLine, User, Role, ...
├── service/      order processing, stock allocation, users, password hashing,
│                 JSON storage, input validation
└── strategy/     the two ways of calculating S
```

Two design patterns are part of the paper. **Strategy** is built: the score is computed by `StandardPriorityStrategy` or `BlacklistedPriorityStrategy`, depending on whether the client is solvent. **Observer**, for order-confirmation notifications, is designed in the UML but not built yet.

Data lives in plain JSON files. Orders go through an `OrderRepository` interface, so they could move to a database without touching the business logic. Passwords are hashed with PBKDF2 (HMAC-SHA256, 120,000 iterations, a random salt for each user).

| File | What's in it |
|---|---|
| `clientList.json`, `products.txt` | Sample clients and products (in the repo) |
| `users.json` | Accounts and password hashes (created on first launch) |
| `orders.json` | Orders (created with the first order) |
| `settings.json` | `K` and the default credit limit (created on first launch) |

In `products.txt`, `quantityD` is the quantity available and `quantityND` the quantity not (yet) available.

## Tests

```bash
cd GESTIONALE-master
./mvnw test        # Windows: .\mvnw.cmd test
```

There are **72 unit tests**, all passing. They cover the logic I'd least like to get wrong: the priority score, the stock queue (including FIFO and blocking), the credit limit, product statuses, roles, shipping zones, input validation and password hashing. The JavaFX screens I test by hand.

They back up the black-box test plan in the paper: TC-02 and TC-03 are covered by `ClientTest` and `PriorityStrategyTest`, TC-04 by `AllocationServiceTest`, TC-06 and TC-07 by `ProductValidatorTest`.

One thing that tripped me up: the project uses Java modules, so running the tests from IntelliJ needs the VM option `--add-reads org.tesina.gestionale=org.junit.jupiter.api`. Running them through Maven needs nothing extra.

## What's not finished

I'd rather be clear about this than let the paper promise more than the code does.

- **No administration screen yet.** `K` and the default credit limit can only be changed in `settings.json`, and a client can only be blacklisted by editing `clientList.json`. Suspended orders can't be released from the app, and a client's debt only ever goes up because payments aren't recorded.
- **No notifications yet.** The Observer pattern, the confirmation e-mails to customer and carrier, the production-delay alerts and the "silent consent" rule are all in the paper but not in the code.
- **No bill and no carrier data per zone.**
- **Only orders have a repository interface.** Clients and products still use concrete JSON classes, so the paper's promise of switching to SQL without touching the business logic is only half true for now.
- Orders can't be edited or cancelled, and users can't change their own password yet.

## Paper vs code

The code follows the *state diagram*: an order from an insolvent client is saved as suspended with its stock already reserved. Orders that find no stock wait in a queue (*in coda*), a state my first diagrams didn't have. The sequence and activity diagrams still show a slightly different flow, and I'm bringing them in line.

The diagrams are PlantUML files in the repo root, with rendered images in [`out/`](out):
[class diagram](out/ClassDiagramModel/Tesina.png),
[strategy pattern](out/StrategyPattern/StrategyPattern.png),
[order activity](out/ActivityDiagramOrderAction/OrderProcessing.png),
[order and solvency sequence](out/SequenceOrder%26Solvency/SequenceOrderSolvency.png),
[edit-product sequence](out/SequenceEditProduct/SequenceEditProduct.png),
[order state diagram](out/StateDiagramAdmin/AdminOrderStateDiagram.png).
