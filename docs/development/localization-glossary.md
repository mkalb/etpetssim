# Localization Glossary

One term per domain concept and locale for the values of the resource bundles `messages_en_US` and
`messages_de_DE`. The style rules for the bundles are in `.claude/rules/i18n.md` ("Wording and Style").

- The en_US column lists terms in lowercase unless they are proper names, abbreviations, or notations (`JDK`,
  `S/B notation`) or the name of a dialog (`About`); their position in a value decides the capitalization (sentence
  case). The de_DE column lists terms with German capitalization.
- Use the listed term for the concept in labels, tooltips, descriptions, and notifications, and use it in compounds
  (`grid width`, `Gitterbreite`). German compounds whose first part is "Zelle" use `Zell-` (`Zellform`, `Zelltyp`).
- The source names the reference that establishes the term; `general` marks a common word of everyday, mathematical,
  or software vocabulary in its usual meaning, and `project` marks a term that this application chooses or defines.
- `English term` in the notes marks an English term that de_DE keeps (`.claude/rules/i18n.md`, "English terms in
  de_DE").
- Terms with the same meaning in several simulations are in "Shared Simulation Terms"; a simulation section repeats
  one only to add a meaning specific to that simulation.
- Add a new concept here before using it in a bundle.

## Application

The application name `Extraterrestrial Pets Simulation` is not translated.

| en_US                   | de_DE                    | Source  | Notes                                                      |
|-------------------------|--------------------------|---------|------------------------------------------------------------|
| `start screen`          | `Startbildschirm`        | general |                                                            |
| `About`                 | `Info`                   | general | dialog title and header link text; common German menu term |
| `header`                | `Kopfzeile`              | general | used in the help text                                      |
| `manual`                | `Anleitung`              | general | simulation docs on GitHub; header link text                |
| `language`              | `Sprache`                | general |                                                            |
| `keyboard shortcut`     | `Tastenkürzel`           | general | used in the help text                                      |
| `user interface`        | `Benutzeroberfläche`     | general |                                                            |
| `command-line argument` | `Kommandozeilenargument` | general | `argument`/`Argument` where the context is clear           |
| `flag`                  | `Flag`                   | general | command-line argument; English term                        |
| `log`                   | `Protokoll`              | general |                                                            |
| `log file`              | `Protokolldatei`         | general |                                                            |
| `logging`               | `Protokollierung`        | general |                                                            |
| `log level`             | `Protokollstufe`         | general |                                                            |
| `console`               | `Konsole`                | general |                                                            |
| `error`                 | `Fehler`                 | general |                                                            |
| `alert`                 | `Meldung`                | general | error dialog                                               |
| `default`               | `Standard`               | general | value of an omitted command-line argument                  |
| `settings file`         | `Einstellungsdatei`      | general | application settings                                       |
| `commit`                | `Commit`                 | general | About dialog; English term                                 |
| `JDK`                   | `JDK`                    | general | About dialog; English term                                 |
| `README`                | `README`                 | general | file name; About dialog; English term                      |
| `repository`            | `Repository`             | general | GitHub link; English term                                  |
| `issue`                 | `Issue`                  | general | GitHub link; English term                                  |

## Simulation Names

Proper names keep their capitalization in en_US. de_DE uses the established German name where one exists and otherwise
the English name; a descriptive title is translated (`Außerirdische Haustiere`).

| en_US                   | de_DE                      | Source                 | Notes             |
|-------------------------|----------------------------|------------------------|-------------------|
| `Conway's Game of Life` | `Conways Spiel des Lebens` | [GoL-en], [GoL-de]     |                   |
| `extraterrestrial pets` | `Außerirdische Haustiere`  | project                | descriptive title |
| `forest-fire model`     | `Waldbrandmodell`          | [Forest-en], [SOC-de]  |                   |
| `Langton's ant`         | `Langton-Ameise`           | [Ant-en], [Ant-de]     |                   |
| `rebound arena`         | `Abprall-Arena`            | project                |                   |
| `simulation lab`        | `Simulationslabor`         | project                | development tool  |
| `Snake`                 | `Snake`                    | [Snake-en], [Snake-de] |                   |
| `Sugarscape`            | `Sugarscape`               | [Sugar-en]             |                   |
| `Wa-Tor`                | `Wator`                    | [WaTor-en], [WaTor-de] |                   |

## Simulation Categories

| en_US                             | de_DE                                    | Source           | Notes                 |
|-----------------------------------|------------------------------------------|------------------|-----------------------|
| `agent- and movement-based model` | `agenten- und bewegungsbasiertes Modell` | project          | start screen category |
| `cellular automaton`              | `zellulärer Automat`                     | [CA-en], [CA-de] | start screen category |

## Grid and Cells

| en_US                  | de_DE                 | Source           | Notes                                         |
|------------------------|-----------------------|------------------|-----------------------------------------------|
| `grid`                 | `Gitter`              | [CA-de]          |                                               |
| `cell`                 | `Zelle`               | [CA-en], [CA-de] |                                               |
| `cell type`            | `Zelltyp`             | project          |                                               |
| `cell state`           | `Zellzustand`         | [CA-en], [CA-de] | e.g., empty, tree, or burning                 |
| `selected cell`        | `ausgewählte Zelle`   | project          |                                               |
| `cell shape`           | `Zellform`            | project          |                                               |
| `triangle`             | `Dreieck`             | general          | cell shape                                    |
| `square`               | `Quadrat`             | general          | cell shape                                    |
| `hexagon`              | `Sechseck`            | general          | cell shape                                    |
| `cell edge`            | `Zellkante`           | project          | side of a cell; `Kante` in neighborhoods      |
| `vertex`               | `Eckpunkt`            | general          | corner of a cell                              |
| `cell edge length`     | `Zellkantenlänge`     | project          |                                               |
| `cell display`         | `Zellanzeige`         | project          |                                               |
| `inner circle`         | `Innenkreis`          | general          | cell display                                  |
| `shape`                | `Form`                | general          | cell display                                  |
| `bordered`             | `mit Rand`            | general          | cell display                                  |
| `emoji`                | `Emoji`               | general          | cell display; English term                    |
| `symbol`               | `Symbol`              | general          | cell display; drawn by the application        |
| `neighborhood`         | `Nachbarschaft`       | [CA-de]          |                                               |
| `neighbor`             | `Nachbar`             | [GoL-de]         | neighboring cell: `Nachbarzelle`              |
| `neighborhood mode`    | `Nachbarschaftsmodus` | project          | on squares: von Neumann or Moore neighborhood |
| `cell connection type` | `Zellverbindungstyp`  | project          | edge or vertex                                |
| `coordinate`           | `Koordinate`          | general          | position of a cell                            |
| `direction`            | `Richtung`            | general          | compass direction of a moving entity          |
| `pixel`                | `Pixel`               | general          |                                               |
| `grid size`            | `Gittergröße`         | project          | width and height of the grid, in cells        |
| `grid edge`            | `Gitterrand`          | project          | boundary of the grid                          |
| `edge behavior`        | `Randverhalten`       | project          | behavior per axis                             |
| `grid edge behavior`   | `Gitterrandverhalten` | project          | behavior of the whole grid                    |
| `wrap`                 | `umlaufend`           | project          | opposite grid edges are connected             |
| `block`                | `blockiert`           | project          | grid edge stops movement                      |
| `absorb`               | `absorbierend`        | project          | grid edge removes what crosses it             |

## Simulation Control and Observation

| en_US                   | de_DE                   | Source    | Notes                                                      |
|-------------------------|-------------------------|-----------|------------------------------------------------------------|
| `simulation`            | `Simulation`            | general   |                                                            |
| `configuration`         | `Konfiguration`         | general   | simulation parameters                                      |
| `section`               | `Bereich`               | general   | collapsible part of a view; announced by screen readers    |
| `configuration section` | `Konfigurationsbereich` | project   | collapsible part of the configuration                      |
| `collapse`              | `einklappen`            | general   | a configuration section                                    |
| `expand`                | `aufklappen`            | general   | a configuration section                                    |
| `structure`             | `Struktur`              | project   | configuration section                                      |
| `layout`                | `Layout`                | project   | configuration section; English term                        |
| `initialization`        | `Initialisierung`       | project   | configuration section                                      |
| `rules`                 | `Regeln`                | project   | configuration section                                      |
| `percentage`            | `Prozentsatz`           | general   | initial share of a cell type                               |
| `probability`           | `Wahrscheinlichkeit`    | general   | chance per step or per trait                               |
| `seed`                  | `Seed`                  | [Seed-en] | initial value of the random number generator; English term |
| `simulation run`        | `Simulationslauf`       | general   | from start to end or cancel                                |
| `control panel`         | `Bedienfeld`            | general   |                                                            |
| `step`                  | `Schritt`               | project   | one update of the grid                                     |
| `step count`            | `Schrittanzahl`         | project   |                                                            |
| `step duration`         | `Schrittdauer`          | project   |                                                            |
| `calculation time`      | `Rechenzeit`            | general   | of a step, without drawing                                 |
| `simulation mode`       | `Simulationsmodus`      | project   |                                                            |
| `step by step`          | `Schritt für Schritt`   | project   | mode: steps at the step duration                           |
| `jump ahead`            | `vorspringen`           | project   | mode: runs the step count, then pauses                     |
| `fast forward`          | `Schnellvorlauf`        | project   | mode: runs step counts until paused                        |
| `preset rule`           | `voreingestellte Regel` | project   | predefined rule offered by a simulation                    |
| `rule input`            | `Regeleingabe`          | project   | text field for a rule                                      |
| `checkbox`              | `Kontrollkästchen`      | general   |                                                            |
| `spinner`               | `Drehfeld`              | general   | number field with arrow buttons; for screen readers        |
| `end of the simulation` | `Simulationsende`       | project   |                                                            |
| `editing tools`         | `Bearbeitungswerkzeuge` | general   | toolbar of a simulation                                    |
| `export`                | `exportieren`           | general   | save the canvas as a file                                  |
| `image`                 | `Bild`                  | general   | PNG image of the simulation canvas                         |
| `select`                | `auswählen`             | general   | a cell or an option                                        |
| `metrics`               | `Metriken`              | general   | observation section                                        |
| `charts`                | `Diagramme`             | general   | observation section                                        |
| `status`                | `Status`                | general   | observation section                                        |

## Shared Simulation Terms

| en_US                       | de_DE                       | Source     | Notes                                                                               |
|-----------------------------|-----------------------------|------------|-------------------------------------------------------------------------------------|
| `age`                       | `Alter`                     | general    | steps since an entity hatched, was born, or spawned                                 |
| `agent`                     | `Agent`                     | [ABM-de]   | individual entity with an ID, e.g., a snake, pet, or egg; observation section       |
| `alive`                     | `lebend`                    | general    | status of an agent; count metrics use `living`                                      |
| `dead`                      | `tot`                       | general    | status of an agent                                                                  |
| `death`                     | `Tod`                       | general    | `deaths`/`Tode` in metrics                                                          |
| `death mode`                | `Todesmodus`                | project    | what happens when an entity dies                                                    |
| `energy`                    | `Energie`                   | general    |                                                                                     |
| `ground`                    | `Boden`                     | project    | free terrain that entities move on                                                  |
| `living`                    | `lebend`                    | general    | not dead; adjective of count metrics                                                |
| `max age`                   | `Max. Alter`                | project    | age at which an entity dies of old age                                              |
| `min reproduction age`      | `Min. Vermehrungsalter`     | project    | age from which an entity can reproduce                                              |
| `min reproduction energy`   | `Min. Vermehrungsenergie`   | project    | energy an entity needs to reproduce; Extraterrestrial pets: a trait                 |
| `min reproduction interval` | `Min. Vermehrungsintervall` | project    | steps between two reproductions; Extraterrestrial pets: a trait                     |
| `old age`                   | `Altersschwäche`            | general    | cause of death: `die of old age`/`an Altersschwäche sterben`; metrics: `Alterstode` |
| `permadeath`                | `endgültiger Tod`           | project    | death mode: a dead entity stays dead                                                |
| `reproduction`              | `Vermehrung`                | [WaTor-de] | verb: `reproduce`/`vermehren`                                                       |
| `wall`                      | `Wand`                      | [Snake-de] | blocks movement                                                                     |

## Conway's Game of Life

Pattern names with the source [GoL-de] follow the German Wikipedia; the other German pattern names translate the
LifeWiki names.

| en_US                          | de_DE                  | Source               | Notes                                                      |
|--------------------------------|------------------------|----------------------|------------------------------------------------------------|
| `alive`                        | `lebend`               | [GoL-en], [GoL-de]   | living cell: `lebende Zelle`                               |
| `dead`                         | `tot`                  | [GoL-en], [GoL-de]   |                                                            |
| `birth`                        | `Geburt`               | [GoL-de]             | a dead cell becomes alive; also the rule checkbox label    |
| `survival`                     | `Überleben`            | [GoL-de]             | a living cell stays alive; also the rule checkbox label    |
| `transition rule`              | `Übergangsregel`       | general              | survival and birth counts                                  |
| `S/B notation`                 | `S/B-Notation`         | [LifeLike-en]        | survival counts, slash, birth counts (`23/3`)              |
| `B/S notation`                 | `B/S-Notation`         | [LifeLike-en]        | B, birth counts, slash, S, survival counts (`B3/S23`)      |
| `changed cell`                 | `veränderte Zelle`     | project              | cell whose state changed in the last step                  |
| `pattern`                      | `Muster`               | [LifeWiki]           |                                                            |
| `still life`                   | `Stillleben`           | [LifeWiki], [GoL-de] |                                                            |
| `oscillator`                   | `Oszillator`           | [LifeWiki], [GoL-de] |                                                            |
| `spaceship`                    | `Raumschiff`           | [LifeWiki], [GoL-de] |                                                            |
| `methuselah`                   | `Methusalem`           | [LifeWiki]           |                                                            |
| `replicator`                   | `Replikator`           | [LifeWiki]           |                                                            |
| `glider gun`                   | `Gleiterkanone`        | [LifeWiki], [GoL-de] |                                                            |
| `block`                        | `Block`                | [LifeWiki], [GoL-de] | still life; not the edge behavior `block`                  |
| `beehive`                      | `Bienenstock`          | [LifeWiki], [GoL-de] |                                                            |
| `loaf`                         | `Brotlaib`             | [LifeWiki], [GoL-de] |                                                            |
| `boat`                         | `Boot`                 | [LifeWiki], [GoL-de] |                                                            |
| `tub`                          | `Kübel`                | [LifeWiki], [GoL-de] |                                                            |
| `blinker`                      | `Blinker`              | [LifeWiki], [GoL-de] |                                                            |
| `toad`                         | `Kröte`                | [LifeWiki], [GoL-de] |                                                            |
| `beacon`                       | `Leuchtfeuer`          | [LifeWiki]           |                                                            |
| `pulsar`                       | `Pulsar`               | [LifeWiki]           |                                                            |
| `pentadecathlon`               | `Pentadecathlon`       | [LifeWiki]           | de.wikipedia calls it `Pulsator`; kept apart from `Pulsar` |
| `glider`                       | `Gleiter`              | [LifeWiki], [GoL-de] |                                                            |
| `lightweight spaceship (LWSS)` | `Segler 1 (LWSS)`      | [LifeWiki], [GoL-de] |                                                            |
| `R-pentomino`                  | `R-Pentomino`          | [LifeWiki], [GoL-de] |                                                            |
| `acorn`                        | `Eichel`               | [LifeWiki]           |                                                            |
| `HighLife replicator`          | `HighLife-Replikator`  | [LifeWiki]           |                                                            |
| `Gosper glider gun`            | `Gosper-Gleiterkanone` | [LifeWiki]           | de.wikipedia uses the English name                         |

## Extraterrestrial Pets

| en_US                  | de_DE                   | Source  | Notes                                              |
|------------------------|-------------------------|---------|----------------------------------------------------|
| `pet`                  | `Haustier`              | project |                                                    |
| `egg`                  | `Ei`                    | project | hatches into a pet                                 |
| `resource`             | `Ressource`             | project | plant or insect                                    |
| `plant`                | `Pflanze`               | project |                                                    |
| `insect`               | `Insekt`                | project |                                                    |
| `terrain`              | `Gelände`               | project | ground, rock, water, or trail                      |
| `rock`                 | `Fels`                  | project |                                                    |
| `water`                | `Wasser`                | project | obstacle; not the free water of Wa-Tor             |
| `trail`                | `Spur`                  | project |                                                    |
| `trait`                | `Merkmal`               | project | inherited value of a pet, e.g., its max energy     |
| `mutation`             | `Mutation`              | project | random change of a trait of a child                |
| `mutation chance`      | `Mutationschance`       | project | probability that a trait of a new egg mutates      |
| `aging start`          | `Alterungsbeginn`       | project | age from which a pet waits more often and may die  |
| `reproduce`            | `vermehren`             | project | lay an egg together with a partner                 |
| `movement cost factor` | `Bewegungskostenfaktor` | project | trait that scales the energy a move costs          |
| `last action`          | `letzte Aktion`         | project | eat, move, reproduce, or wait; died for a dead pet |
| `died`                 | `gestorben`             | project | last action of a pet that died in this step        |
| `pet ID`               | `Haustier-ID`           | project | identifier of a pet                                |
| `parents`              | `Eltern`                | project | the two pets that laid the egg of a pet            |
| `children`             | `Kinder`                | project | all eggs a pet laid with a partner, hatched or not |
| `max energy`           | `Max. Energie`          | project | trait: largest energy a pet can hold               |
| `food`                 | `Nahrung`               | project | current amount of a plant or insect; not `Futter`  |
| `max food`             | `Max. Nahrung`          | project | amount up to which a plant or insect regrows       |
| `bite`                 | `Bissen`                | project | food that a pet eats in one step                   |

## Forest-Fire Model

| en_US          | de_DE              | Source      | Notes                  |
|----------------|--------------------|-------------|------------------------|
| `tree`         | `Baum`             | [Forest-en] |                        |
| `burning tree` | `brennender Baum`  | [Forest-en] |                        |
| `burned tree`  | `verbrannter Baum` | project     | tree that burned down  |
| `empty cell`   | `leere Zelle`      | [Forest-en] |                        |
| `tree density` | `Baumdichte`       | project     | initial share of trees |
| `tree growth`  | `Baumwachstum`     | [Forest-en] | probability per step   |
| `lightning`    | `Blitzschlag`      | [Forest-en] | probability per step   |

## Langton's Ant

| en_US       | de_DE           | Source             | Notes                                                    |
|-------------|-----------------|--------------------|----------------------------------------------------------|
| `ant`       | `Ameise`        | [Ant-en], [Ant-de] |                                                          |
| `turn rule` | `Drehregel`     | [Ant-en]           | letters L, R, L2, R2, N, U                               |
| `U-turn`    | `Kehrtwende`    | general            | letter U                                                 |
| `no turn`   | `keine Drehung` | general            | letter N                                                 |
| `terrain`   | `Gelände`       | project            | cell state that decides the turn; `color` in the sources |
| `unvisited` | `unbesucht`     | project            |                                                          |
| `visited`   | `besucht`       | project            | counterpart of `unvisited`                               |
| `highway`   | `Highway`       | [Ant-en]           | periodic pattern after about 10,000 steps; English term  |

## Rebound Arena

| en_US                   | de_DE                       | Source  | Notes                        |
|-------------------------|-----------------------------|---------|------------------------------|
| `rebounder`             | `Abpraller`                 | project |                              |
| `knocked-out rebounder` | `ausgeschalteter Abpraller` | project | hit by another rebounder     |
| `broken wall`           | `zerbrochene Wand`          | project | wall a rebounder bounced off |

## Snake

| en_US               | de_DE               | Source                 | Notes                                    |
|---------------------|---------------------|------------------------|------------------------------------------|
| `snake`             | `Schlange`          | [Snake-en], [Snake-de] |                                          |
| `head`              | `Kopf`              | project                | head of a snake                          |
| `segment`           | `Segment`           | project                | body part of a snake                     |
| `food`              | `Futter`            | [Snake-de]             | the only food type                       |
| `growth`            | `Wachstum`          | project                | segments added after eating              |
| `points`            | `Punkte`            | [Snake-de]             |                                          |
| `bonus per segment` | `Bonus pro Segment` | project                | extra points per segment for eating food |
| `strategy`          | `Strategie`         | project                | movement strategy of a snake             |
| `food hunter`       | `Futterjäger`       | project                | strategy that favors food                |
| `food avoider`      | `Futtermeider`      | project                | strategy that eats only as a last resort |
| `roaming`           | `umherstreifend`    | project                | strategy: straight on or small turns     |
| `straight`          | `geradeaus`         | project                | strategy that keeps its direction        |
| `vertical`          | `vertikal`          | project                | strategy that prefers moves up and down  |
| `sideways`          | `seitwärts`         | project                | strategy that avoids vertical moves      |
| `coiled`            | `eingerollt`        | project                | strategy: close to its own body          |
| `spread out`        | `weiträumig`        | project                | strategy: away from its own body         |
| `respawn`           | `Respawn`           | project                | death mode; gaming term; English term    |

## Sugarscape

| en_US            | de_DE             | Source                   | Notes                                                      |
|------------------|-------------------|--------------------------|------------------------------------------------------------|
| `agent`          | `Agent`           | [Sugar-en], [ABM-de]     |                                                            |
| `sugar`          | `Zucker`          | [Sugar-en], [Sugar-book] | the resource of a cell                                     |
| `sugar cell`     | `Zuckerzelle`     | project                  | cell with a sugar resource, also with 0 sugar              |
| `sugar peak`     | `Zuckergipfel`    | project                  |                                                            |
| `sugar band`     | `Zuckerband`      | project                  | cells with the same sugar capacity around a sugar peak     |
| `sugar capacity` | `Zuckerkapazität` | [Sugar-book]             | maximum sugar of a cell                                    |
| `metabolism`     | `Stoffwechsel`    | [Sugar-en], [Sugar-book] | energy an agent uses per step                              |
| `vision`         | `Sichtweite`      | [Sugar-en], [Sugar-book] |                                                            |
| `regeneration`   | `Regeneration`    | project                  | sugar that grows back per step; `growback` in [Sugar-book] |
| `harvest`        | `ernten`          | [Sugar-book]             | an agent takes all sugar of its cell                       |
| `terrain`        | `Gelände`         | project                  | ground under sugar and agents                              |
| `replacement`    | `Ersatz`          | project                  | death mode: a new agent for each dead agent                |
| `max age`        | `Max. Alter`      | project                  | applies only with the death mode replacement               |
| `sugar level`    | `Zuckerstufe`     | project                  | low, medium, or high; editing tool                         |
| `total sugar`    | `Gesamtzucker`    | project                  | current sugar of all cells; not cumulative                 |
| `starvation`     | `Hungertod`       | project                  | death without energy                                       |
| `Gini index`     | `Gini-Index`      | project                  | inequality of the agent energy, 0 to 100                   |

## Wa-Tor

| en_US       | de_DE        | Source                 | Notes                        |
|-------------|--------------|------------------------|------------------------------|
| `fish`      | `Fisch`      | [WaTor-en], [WaTor-de] | count label: `fish`/`Fische` |
| `shark`     | `Hai`        | [WaTor-en], [WaTor-de] | count label: `sharks`/`Haie` |
| `predator`  | `Räuber`     | [WaTor-en], [WaTor-de] | the sharks                   |
| `prey`      | `Beute`      | [WaTor-en], [WaTor-de] | the fish                     |
| `creature`  | `Tier`       | project                | fish or shark                |
| `water`     | `Wasser`     | [WaTor-de]             | empty cell                   |
| `offspring` | `Nachkommen` | project                | children of a creature       |

## Simulation Lab

| en_US             | de_DE               | Source  | Notes                                               |
|-------------------|---------------------|---------|-----------------------------------------------------|
| `highlighted`     | `hervorgehoben`     | project |                                                     |
| `normal`          | `normal`            | project |                                                     |
| `color mode`      | `Farbmodus`         | project |                                                     |
| `base layer`      | `Grundebene`        | project | canvas layer drawn once at the start                |
| `checkerboard`    | `Schachbrett`       | general | base layer                                          |
| `painter test`    | `Zeichentest`       | project | base layer with the drawing variants                |
| `cell text`       | `Zelltext`          | project | coordinates and variant numbers of the base layer   |
| `grid background` | `Gitterhintergrund` | project | background of the grid behind the base layer        |
| `distribution`    | `Verteilung`        | general | how the highlighted cells are placed at the start   |
| `ring`            | `Ring`              | project | cells at the same neighborhood distance from a cell |
| `shuffle`         | `gemischt`          | general | distribution: the first cells of a shuffled list    |
| `grid model`      | `Gittermodell`      | project | how the cells of a grid are stored                  |
| `sparse`          | `dünn besetzt`      | general | grid model that stores only the non-default cells   |
| `array`           | `Array`             | general | grid model with one entry per cell; English term    |
| `test interval`   | `Testintervall`     | project | demo input of the interval spinners                 |

## Sources

- [ABM-de] German Wikipedia, "Agentenbasierte Modellierung"
- [Ant-de] German Wikipedia, "Ameise (Turingmaschine)"
- [Ant-en] English Wikipedia, "Langton's ant"
- [CA-de] German Wikipedia, "Zellulärer Automat"
- [CA-en] English Wikipedia, "Cellular automaton"
- [Forest-en] English Wikipedia, "Forest-fire model"
- [GoL-de] German Wikipedia, "Conways Spiel des Lebens"
- [GoL-en] English Wikipedia, "Conway's Game of Life"
- [LifeLike-en] English Wikipedia, "Life-like cellular automaton"
- [LifeWiki] LifeWiki, the wiki of the Conway's Game of Life community
- [Seed-en] English Wikipedia, "Random seed"
- [Snake-de] German Wikipedia, "Snake (Computerspiel)"
- [Snake-en] English Wikipedia, "Snake (video game genre)"
- [SOC-de] German Wikipedia, "Selbstorganisierte Kritikalität" (`Drossel-Schwabl-Modell für Waldbrände`)
- [Sugar-book] Joshua M. Epstein, Robert Axtell: "Growing Artificial Societies: Social Science from the Bottom Up",
  Brookings Institution Press and MIT Press, 1996; the link leads to a summary of its rules in JASSS
- [Sugar-en] English Wikipedia, "Sugarscape"
- [WaTor-de] German Wikipedia, "Wator"
- [WaTor-en] English Wikipedia, "Wa-Tor"

[ABM-de]: https://de.wikipedia.org/wiki/Agentenbasierte_Modellierung
[Ant-de]: https://de.wikipedia.org/wiki/Ameise_(Turingmaschine)
[Ant-en]: https://en.wikipedia.org/wiki/Langton%27s_ant
[CA-de]: https://de.wikipedia.org/wiki/Zellul%C3%A4rer_Automat
[CA-en]: https://en.wikipedia.org/wiki/Cellular_automaton
[Forest-en]: https://en.wikipedia.org/wiki/Forest-fire_model
[GoL-de]: https://de.wikipedia.org/wiki/Conways_Spiel_des_Lebens
[GoL-en]: https://en.wikipedia.org/wiki/Conway%27s_Game_of_Life
[LifeLike-en]: https://en.wikipedia.org/wiki/Life-like_cellular_automaton
[LifeWiki]: https://conwaylife.com/wiki/
[Seed-en]: https://en.wikipedia.org/wiki/Random_seed
[Snake-de]: https://de.wikipedia.org/wiki/Snake_(Computerspiel)
[Snake-en]: https://en.wikipedia.org/wiki/Snake_(video_game_genre)
[SOC-de]: https://de.wikipedia.org/wiki/Selbstorganisierte_Kritikalit%C3%A4t
[Sugar-book]: https://jasss.soc.surrey.ac.uk/12/1/6/appendixB/EpsteinAxtell1996.html
[Sugar-en]: https://en.wikipedia.org/wiki/Sugarscape
[WaTor-de]: https://de.wikipedia.org/wiki/Wator
[WaTor-en]: https://en.wikipedia.org/wiki/Wa-Tor
