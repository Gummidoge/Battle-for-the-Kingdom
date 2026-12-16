# Battle for the Kingdom — Object-Oriented Programming Concepts Report

## Overview
Battle for the Kingdom is a two-player Java strategy game on an 8×8 battlefield. Each player controls a Warrior, Archer, and Mage. The console application is the required interface; an optional Java Swing interface uses the same game rules. The design separates domain objects (`model`), gameplay rules (`service`), user interaction (`app`), and custom exceptions (`exception`).

## Encapsulation
`Character` stores its health, owner, position, combat statistics and inventory as private fields and exposes methods such as `takeDamage(int)`, `heal(int)` and `move(Coordinate)`. Damage cannot reduce HP below zero, and healing is capped at maximum health. `Inventory` stores items in a private list, exposes an unmodifiable view through `getItems()`, and manages capacity through its own methods. `GameManager` maintains private turn and action flags; clients invoke methods such as `selectCharacter`, `moveActiveCharacter`, `attack`, and `endTurn` instead of modifying those flags directly.

## Abstraction
`Character` is an abstract base class providing common properties and operations, while delegating its special ability to the abstract `useSpecialAbility(Character)` method. `Item` is an abstract base class for inventory objects; `Tile` is an abstract base class for board tiles. This keeps shared concepts in one place while allowing different behavior in subclasses.

## Inheritance and method overriding
`Warrior`, `Archer`, and `Mage` extend `Character`. They inherit shared state and methods but implement `useSpecialAbility(Character)` differently: Warrior activates Shield, Archer fires Power Shot, and Mage heals an ally. Warrior also overrides defense-related behavior to implement Shield's damage reduction. `HealthPotion` extends `Item`, and different tile types extend `Tile`.

## Polymorphism and dynamic dispatch
The code stores different character subclasses in `List<Character>` references (for example, in `Player` and `GameManager`). Game rules can inspect common character properties without duplicating logic for each class. Calls to overridden methods are resolved based on the actual object at runtime. The concrete special abilities are invoked through validation and type-aware routing in `CombatController` and `GameManager`, preventing an invalid action from consuming a turn.

## Interfaces
`model.Usable` is a Java interface defining `boolean use(Character character)`. The abstract `Item` class implements this contract, and `HealthPotion` provides the concrete effect. `InventoryManager.useItem` uses a `Usable` reference to invoke an item effect. This gives future inventory items a common contract independent of their implementation. The interface was added during final rubric verification; the final UML must show `Item implements Usable` and the method signature.

## Composition and aggregation
Each `Character` creates and owns an `Inventory` instance; an inventory contains item references. `Battlefield` creates and contains a 2D array of `Tile` objects. Each `Player` maintains a collection of its characters. `GameManager` aggregates the two players and their character lists and creates the `MovementController`, `CombatController`, and `InventoryManager` services used to enforce game rules. These relationships keep responsibility for state and validation clear.

## Constructors, object lifecycle, and resource handling
Constructors initialize player identity, character statistics, inventory capacity, health, and starting positions. `Battlefield` initializes its grid with floor tiles; obstacles are placed at defined coordinates. `GameManager` initializes its player list and turn status. `Scanner` is used for console input. The run scripts use temporary compilation directories and clean them up when finished.

## Collections and generics
`Player` and `GameManager` use typed `List<Character>` collections; `Inventory` uses a typed `List<Item>` with a maximum capacity of three. The API uses unmodifiable collection views where appropriate to avoid uncontrolled changes to game state.

## Custom exceptions and error handling
`InvalidMoveException` and `InvalidActionException` communicate invalid gameplay operations, such as moves through obstacles, illegal attack ranges, friendly fire, unavailable special abilities, and invalid inventory operations. The console catches and reports expected failures, allowing players to retry without losing a valid action.

## Architecture and separation of concerns
`model` contains the game data, `service` contains rules and validation, `app` displays and receives input, and `exception` contains domain exceptions. The console and optional Swing visual interface both call `GameManager`, rather than implementing separate rules. `MovementController` uses `Pathfinder` for valid movement; `CombatController` validates combat and abilities; `InventoryManager` handles item effects and transfers.

## Testing and verification
The project includes automated tests for initialization, pathfinding, movement and boundaries, attacks and line of sight, defensive abilities, healing and cooldowns, potions and transfers, alternating turns, victory, and a complete console match. The rubric audit reported **49 automated checks passed, 0 failures, and six items requiring human review** in the latest local run. This does not substitute for checking the final UML and presentation manually.

## Design evolution
The team began with a shared class diagram and implemented the model and services on feature branches. Later integration work connected `CombatController` to `GameManager`, fixed Mage ally-healing validation, added dedicated regression tests, and introduced a `Usable` interface to satisfy the explicit interface requirement. The final diagram and documentation should be checked against the merged source code after all PRs are integrated.

## Before submission
Confirm that the final UML covers the concrete Mage class, `Usable` interface, `ConsoleGame`, and major GameManager/CombatController/InventoryManager associations. Confirm the GitHub history documents contributions by all team members, and ensure the live presentation shows a complete game from selection to victory.
