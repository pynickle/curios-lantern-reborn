# Curios Lantern Reborn

Hip-mounted wearable lanterns, accessory belt slots, size-tier scaling, and movement-driven pendulum rendering for players in Minecraft.

## Language

**Wearable Lantern**:
A lantern item that can be equipped into a **Belt Slot** and rendered at a player's **Hip Mount**.
_Avoid_: Curio lantern, hip item, belt light

**Belt Slot**:
An accessory inventory slot on a player dedicated to holding a **Wearable Lantern** (mapped to Curios `belt` on NeoForge and Trinkets `legs/belt` on Fabric).
_Avoid_: Hip slot, waist slot

**Size Tier**:
One of three visual scale categories—`Standard`, `Medium`, or `Large`—that determines the scale factor and vertical offset of a rendered **Wearable Lantern**.
_Avoid_: Scale preset, renderer type

**Hip Mount**:
The left- or right-side torso anchor point where a **Wearable Lantern** hangs on a player, shifting with crouch posture and alternating sides when multiple lanterns are worn.
_Avoid_: Anchor, hip offset

**Pendulum Swing**:
The movement-driven pitch and roll sway applied to a rendered **Wearable Lantern** in response to player horizontal and vertical motion.
_Avoid_: Cape math, lantern wobble
