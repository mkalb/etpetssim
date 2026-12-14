# Sounds for the Simulations

**Status:** idea (not planned; after the 1.0 release, possibly never)

**Related issues:** none yet; related: #58 (idea 6, per-step events), #125 (exception for `java.desktop`)

## Idea

Short sounds accompany noticeable events of a simulation, e.g., when a pet lays an egg or a new pet hatches in ET Pets.
Good use cases have to be found first; without them, the idea is not pursued.

## Use Cases

A sound fits an event that is rare enough to be heard on its own and that means something to the user. An event that
happens many times per step only causes constant noise.

| Simulation             | Assessment                                                                             |
|------------------------|----------------------------------------------------------------------------------------|
| ET Pets                | best candidate: egg laid, pet hatched, pet died                                        |
| Snake                  | possible with few snakes: food eaten, snake died                                       |
| Wa-Tor                 | not for single events: many sharks eat in each step; possible: fish or sharks died out |
| Forest-fire model      | possible: lightning strike, if it is rare with the chosen probability                  |
| Sugarscape             | open; no obvious event                                                                 |
| Rebound arena          | open; collisions are probably too frequent                                             |
| Conway's Game of Life  | no sense                                                                               |
| Langton's ant          | no sense                                                                               |

An event that all simulations share, such as the end of a run, is a further candidate.

## Constraints

- Events: the simulations record only values per step today, not single events. The sounds need the per-step events of
  #58 (idea 6) or a similar mechanism.
- Frequency: limit the number of sounds per time, and combine equal events of a step into one sound. Batch mode and very
  short step durations play no sounds.
- Control: sounds are off by default or can be muted easily, and the choice is saved as an application setting.
- Technology: either `javafx.media` (`AudioClip`), a new dependency with native libraries per platform, or
  `javax.sound.sampled` of the JDK, which belongs to `java.desktop` and needs a further exception to the rule in
  `AGENTS.md`.
- Sound files: created for this project or with a compatible license, which is documented in `THIRD-PARTY-LICENSES`.

## Open Questions

- Which events are worth a sound, and do they still help after several minutes?
- Are the sounds realistic noises or short abstract tones?
- Which technology works on Windows and Linux without additional system libraries, and how much does it add to the size
  of the distribution?
- Is there one setting for all simulations or one per simulation, and is there a volume control?
