## New quality tool added
- jqwik
- Property based testing that generates seeds, states, and valid action sequences
- Checks invariants  

## Bugs to be fixed
- Shields don't stop poison
- Losing gold when buying with full inventory
- Continue puts you somewhere else
- If time permits the rest of the bugs in bugs.md

## Testing 
- Important gameplay paths aren't tested 
  (throw, drop, pickup, stairs, closedoor, wandzapper, examiner)
- savestore needs to be tested as saving has a bug
- Test other importmant classes (not yet determined)

## What is to be done
- Find the location of all the bugs (Either using tests or agent help)
- Fix these game breaking issues
- Write tests for importmant gameplay paths that aren't tested
- Time permitted, fix all bugs in bugs.md using the same method and write more tests for classes or methods

## Discovered along the way
- killMonster in gamesession.java has a big method with a CCM of 16, lowering that would help readability
- 