## New quality tool added
- jqwik
- Property based testing that generates seeds, states, and valid action sequences
- Checks invariants  

## Bugs to be fixed
- Shields don't stop poison (fixed) 
- Losing gold when buying with full inventory (fixed) 
- Continue puts you somewhere else (fixed) 
- If time permits the rest of the bugs in bugs.md

## Testing 
- Important gameplay paths aren't tested 
  (throw, drop, pickup, stairs, closedoor, wandzapper, examiner) (Tested)
- savestore needs to be tested as saving has a bug (Tested)
- Test other importmant classes (not yet determined)

## What is to be done
- Find the location of all the bugs (Either using tests or agent help)
- Fix these game breaking issues
- Write tests for importmant gameplay paths that aren't tested
- Time permitted, fix all bugs in bugs.md using the same method and write more tests for classes or methods

## Discovered along the way
- killMonster in gamesession.java is a big method with a CCM of 16, lowering that would help readability (Done)
- Quality gates: JaCoCo minimums of 40% line coverage and 30% branch coverage project-wide, enforced by `mvnw.cmd verify`
- Mutation-testing gate: at least 20% mutation score for `GameSession`, checked with `mvnw.cmd pitest:mutationCoverage` (current baseline is 22%)
- Next mutation-testing goal: raise `GameSession` to at least 30% by reviewing surviving and uncovered mutants and adding meaningful tests
- fix spotbugs backlog (Done; 47 baseline findings resolved)
- add more tests for combat, engine, quest, persist (tested)

- Code wide mutation score should be looked at rather than just in gamesession