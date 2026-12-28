# Sounds for the Simulations

**Status:** idea (not planned; after the 1.0 release, possibly never)

**Related issues:** none yet; related: #125 (exception for `java.desktop`), #277 (notification when a simulation ends
by itself, without a sound)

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
| Forest-fire model      | possible: lightning strike, on small grids or with a low probability                   |
| Sugarscape             | possible: agents died out; single deaths are probably too frequent                     |
| Rebound arena          | possible: wall broken, rebounder knocked out; collisions are probably too frequent     |
| Conway's Game of Life  | no sense                                                                               |
| Langton's ant          | no sense                                                                               |

The end of a run is a further candidate, because all simulations share it and it is rare. It is the best first trial
after the 1.0 release: a short sound, off by default, that builds on the detection of the end in #277 and needs no
events of single simulations. The sounds of ET Pets follow only if this trial proves useful.

## Constraints

- Events: the simulations record only values per step today, not single events, but many events follow from the
  difference between two steps:
    - cumulative counters: deaths in ET Pets, Snake, and Sugarscape, food eaten in Snake, lightning strikes in the
      Forest-fire model, and broken walls and knocked-out rebounders in the Rebound arena,
    - cell counts that drop to zero: an extinction, e.g., in Wa-Tor or Sugarscape.

  Only laid eggs and hatched pets in ET Pets have no counter yet. The per-step events of `ui-statistics-ideas.md`
  (Topic 11) would help, but are not a prerequisite.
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
