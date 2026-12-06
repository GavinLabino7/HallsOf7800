## Initial Baseline 

## index.html
instructions - 30%
Branhes - 20%
Lines - 30%
Methods - 37%
Classes - 66%

## Coverage by subsystem
world: Line - 74% Branch - 54%
util: Line - 83% Branch - 63%
effect: Line - 60% Branch - 38%
progression: Line - 48% Branch - 18%
gen: Line - 50% Branch - 40%
entity: Line - 41% Branch - 8%
combat: Line - 35% Branch - 14%
engine: Line - 30% Branch - 16%
persist: Line - 23% Branch - 14%
quest: Line - 21% Branch - 7%
ui: Line - 0% Branch - 0%
app: Line - 0% Branch - 0%
ui.audio: Line - 0% Branch - 0%

## Risks and weaknesses
- Core commands throwCommand, dropCommand, pickupCommand, stairsCommand, closerdoorCommand, wandzapper, and examiner have zero test coverage
- Continue can restore an incorrect position
- 5 bugs listed in bugs.md are present
- overall low branch coverage
- no enforced coverage threshold in pom.xml

## Final Baseline

## index.html
instructions - 76%
branches - 61%
lines - 74%
methods - 82%
classes - 97%

## Coverage by subsystem
world: Line - 93% Branch - 78%
util: Line - 84% Branch - 75%
effect: Line - 82% Branch - 70%
progression: Line - 90% Branch - 71%
gen: Line - 78% Branch - 67%
item: Line - 88% Branch - 82%
entity: Line - 88% Branch - 71%
combat: Line - 89% Branch - 71%
engine: Line - 78% Branch - 61%
persist: Line - 81% Branch - 65%
quest: Line - 77% Branch - 65%
ui: Line - 44% Branch - 21%
app: Line - 33% Branch - 44%
ui.audio: Line - 63% Branch - 48%

## Risks and weaknesses remaining
- The guardian-floor bug remains unresolved: players can fall past a guardian before defeating it
- The UI subsystem has comparatively low coverage at 44% line and 21% branch coverage
- Quest and persistence branch coverage remains 65%, leaving meaningful state combinations uncovered

