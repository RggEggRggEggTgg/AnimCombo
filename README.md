# AnimCombo

AnimCombo is a Fabric 1.20.1 combat overhaul focused on readable, animated, non-graphic combat reactions.

## Features

- Weapon-specific player attack poses for swords, axes, tridents and unarmed attacks.
- Three distinct combo-step poses, synchronized to other clients.
- Combo tracking rewards changing weapon type or hit zone; repeating the same attack has reduced follow-up damage.
- Hit-zone reactions: upper-body hits briefly stagger, torso hits trigger a short recoil, and leg hits slow movement.
- Repeated varied torso hits can temporarily disable offhand use, shown with a non-graphic arm pose.
- A shield user can right-click during a combo to break it, even during a stun. The escape consumes a small amount of shield durability and exhaustion.
- Falling axe impacts create a nearby knockback shockwave with particles and sound.
- Recovery: ordinary healing clears major combat impairments after health reaches 75%; golden apples clear them immediately.
- Short-lived combo knockback control keeps reactions readable without suppressing knockback indefinitely.

## Requirements

- Minecraft Java Edition 1.20.1
- Fabric Loader 0.15.11 or newer
- Fabric API

## Build

GitHub Actions builds the mod on every push and on manual workflow dispatch. Download the `AnimCombo-1.20.1` artifact from the successful Actions run. The compiled mod is in `build/libs`.

## Notes

The mod uses vanilla status effects as short-lived synchronized animation markers, so no extra networking library is required. Combat reactions are visual/gameplay effects and do not include graphic injury effects.
