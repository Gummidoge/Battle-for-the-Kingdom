# Movement Controller

## Overview

The movement subsystem validates and executes character
movement on the 8x8 battlefield.

## Components

### MovementController

Responsible for:

- Validating character state.
- Checking battlefield boundaries.
- Enforcing movement range.
- Rejecting obstacles and occupied destinations.
- Checking whether a continuous path exists.
- Updating character position after successful validation.
- Throwing InvalidMoveException for illegal movement.

### Pathfinder

Uses Breadth-First Search (BFS) to explore reachable
positions in four cardinal directions.

The algorithm uses:

- A queue to process positions by distance.
- A set to prevent repeated visits.
- A BiPredicate to determine whether a cell is traversable.
- Java records to represent positions and search nodes.

## Algorithm Complexity

Time complexity: O(V + E) graph exploration.
Space complexity: O(V).

V represents reachable battlefield cells.
E represents connections between adjacent cells.

Character occupancy checks add additional validation cost.

## Error Handling

Invalid movement throws InvalidMoveException before
changing the character's position.

## Testing

Run pathfinding tests:

    ./scripts/run-tests.sh

Run isolated movement controller tests:

    ./scripts/run-movement-tests.sh

Test coverage includes:

- Horizontal and vertical movement.
- Movement range restrictions.
- Battlefield boundaries.
- Obstacle avoidance.
- Occupied squares.
- Unreachable destinations.
- Eliminated characters.
- Zero-distance movement.
- Preservation of position after invalid movement.

## Integration

MovementController follows the initial project UML.

The Pathfinder helper separates the search algorithm
from the game-specific movement rules.

GameManager is responsible for turn ownership,
movement consumption, and turn progression.

## Current Limitations

Controller tests currently use isolated model fixtures.

Integration with the real Character, Coordinate,
Battlefield, and exception classes has been verified
through compilation and targeted movement tests.

Run production integration tests:

    ./scripts/run-real-movement-tests.sh

Final integration with the GameManager turn system
and complete game loop remains pending.

The caller must provide all battlefield characters
for accurate occupancy validation.
