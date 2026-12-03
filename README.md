# CR7 Progress Bar & Pitch (White & Red Edition)

A **Cristiano Ronaldo (CR7)** White & Red themed progress bar and interactive Pitch Pet Tool Window plugin for **JetBrains Rider** and IntelliJ-based IDEs.

---

## Live Demo

![CR7 White & Red Progress Bar and Pitch Tool Window](docs/cr7-demo.gif)

---

## Features

- **CR7 White & Red Progress Bar**
  - **0%–84%:** Full-body CR7 #7 sprite dribbling forward along the White → Red progress bar toward the goal net.
  - **85%–100%:** Automatic transition to the iconic **"SIUUU!"** leap celebration with stadium shockwave & sparks.
  - **Indeterminate Mode:** Sweeping stadium spotlight with CR7 sprinting back and forth.
- **CR7 Pitch Tool Window** (`CR7 Pitch` at the bottom of Rider)
  - Autonomous dribbling, watching, and resting states.
  - **SIUUU!** button (or click CR7) to trigger the celebration jump.
  - **Free Kick** button to shoot at the goal net and celebrate on impact.
  - Click anywhere on the pitch to move CR7 there.
- **Settings (`Settings | Tools | CR7 Progress Bar`)**
  - Switch between **White & Red (CR7 #7)** and **Red & White (Home #7)** kits.
  - Adjust bar height (`18–40 px`) and toggle celebration, goal net, and sparks.

---

## Build & Install

```powershell
.\gradlew.bat buildPlugin
```

Install `build/distributions/cr7-progress-bar-1.0.0.zip` in Rider via **Settings | Plugins | ⚙ | Install Plugin from Disk...** and restart Rider.
