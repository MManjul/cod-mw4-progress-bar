# COD MW4 Progress Bar

A **Call of Duty: Modern Warfare 4** themed tactical progress bar plugin for **JetBrains Rider** and IntelliJ-based IDEs.

Replace the default IDE loading bars with animated Task Force 141 operators, iconic weapons, muzzle flashes, flying tracer rounds, ejecting brass shell casings, and classic hitmarker effects.

---

## Live Demo

### Rider UI Locations (Status Bar, Background Tasks & Modal Dialogs)
![COD MW4 Progress Bar in Rider UI Locations](docs/demo-places.gif)

### Operators, Weapons & HUD Themes
![COD MW4 Operators, Weapons and HUD Themes](docs/demo-loadouts.gif)

### COD MW4 Pet Tool Window (Capt. Soap MacTavish & Companions)
![COD MW4 Pet Tool Window](docs/demo-pet-window.gif)

---

## Features

- **Task Force 141 Operators**
  - **Simon "Ghost" Riley** — skull balaclava, tactical shades, comms headset
  - **Capt. John Price** — boonie hat, beard, tactical rig
  - **Sgt. "Soap" MacTavish** — signature mohawk, tactical vest
  - **Sgt. Kyle "Gaz" Garrick** — tactical cap, comms headset
- **Weapons** (with distinct silhouettes & fire rates)
  - **M4A1 Carbine**
  - **AK-47**
  - **MP5 SMG**
  - **Intervention Sniper**
- **Tactical Companions / Pets** (trailing behind your operator)
  - **Riley (Tactical K9)** — German Shepherd with tactical harness & wagging tail
  - **Mini UAV Drone** — hovering quad-rotor drone with glowing sensor eye
  - **RC-XD Recon Car** — rolling recon car with blinking LED & antenna
  - **None** — solo operator mode
- **HUD Themes**
  - **NVG Tactical Green**
  - **MW4 Amber Gold**
  - **Spec Ops Crimson**
- **Combat & HUD Effects**
  - Muzzle flash & high-velocity tracer bullets
  - Ejecting spinning brass shell casings with gravity
  - Tactical rangefinder tick marks
  - Target reticle & classic `X` hitmarker flash
  - **Indeterminate Mode:** Sweeping UAV Recon radar pulse with patrolling operator

---

## Installation

### Option 1: Install from GitHub Releases (Recommended)
1. Download `cod-mw4-progress-bar-1.0.0.zip` from the [Releases](https://github.com/MManjul/cod-mw4-progress-bar/releases) page.
2. Open **JetBrains Rider** (or any IntelliJ-based IDE).
3. Go to **Settings / Preferences | Plugins**.
4. Click the gear icon (**⚙**) → **Install Plugin from Disk...**
5. Select the downloaded `.zip` file and restart the IDE.

### Option 2: Build from Source
Requires **JDK 17+**.

```bash
git clone https://github.com/MManjul/cod-mw4-progress-bar.git
cd cod-mw4-progress-bar
./gradlew buildPlugin
```

On Windows:
```powershell
.\gradlew.bat buildPlugin
```

The installable archive will be created at:
```text
build/distributions/cod-mw4-progress-bar-1.0.0.zip
```

---

## Configuration

Customize your loadout anytime in:
**Settings / Preferences | Tools | COD MW4 Progress Bar**

- Choose your **Operator**, **Weapon**, **HUD Theme**, and **Bar Height (px)**.
- Toggle **Muzzle flash & tracers**, **Shell casings**, **Rangefinder ticks**, and **Hitmarker**.
- Preview both **Determinate** and **Indeterminate** progress bars live inside the settings panel.

---

## Project Structure

```text
src/main/
├── java/com/codmw4/progressbar/ui/
│   └── Mw4ProgressBarUi.java            # Swing ComponentUI factory entry point
├── kotlin/com/codmw4/progressbar/
│   ├── Mw4ProgressBarLafListener.kt     # LAF & startup UIManager registration
│   ├── settings/
│   │   ├── Mw4ProgressBarSettings.kt    # Persistent loadout & HUD settings
│   │   └── Mw4ProgressBarConfigurable.kt# Settings UI + live animated preview
│   └── ui/
│       ├── Mw4ProgressBarUi.kt          # Determinate & Indeterminate progress bar renderer
│       └── Mw4SpriteRenderer.kt         # Operators, weapons, tracers, casings & hitmarkers
└── resources/META-INF/
    └── plugin.xml                       # Plugin descriptor & extension points
```
