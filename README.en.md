# Battery Saver

![Developed with OpenAI Codex](https://img.shields.io/badge/Developed_with-OpenAI_Codex-412991?logo=openai&logoColor=white)

**[Download APK](https://raw.githubusercontent.com/RobertBenedikt/batteryserver/refs/heads/main/BatterySaver.apk?version=12)** · [Česky](README.md) · [SHA-256](update.json) · Android 8+ · Czech interface

**Robert Benedikt** · Independent community project.

> [!IMPORTANT]
> **Switching phone charging on and off directly usually requires root access.** On the supported Galaxy Note8 (greatlte, Android 13), we verified that Battery Saver automatically paused charging after a reboot with **Magisk** configured to grant persistent superuser (su) access. Rooted ADB debugging alone does not give the app persistent access. Magisk is one option for managing root. Root alone does not guarantee support for other phones.
>
> **No root required** for monitoring, history, alerts or Home Assistant smart plug control. On a Pixel running GrapheneOS, Battery Saver monitors the 80% threshold. The OS controls charging.

Monitor charge level and temperature on an Android phone that stays plugged in for weeks, such as a home server or wall panel. Battery Saver updates the former batteryserver app in place. Keep it installed to preserve settings.

## Dashboard in version 2.0

- The gauge shows battery level and status. Temperature, current and voltage appear below it. The profile card shows saved thresholds and the control method.
- Tap **Upravit profil a meze** to edit the profile. Choose **Profil → Vlastní → Meze nabíjení** for both sliders. Expand **Další nastavení** for the control method, Note8 access check and Home Assistant URL.
- **Historie** opens recorded readings. **Nastavení** contains updates, diagnostics and an option to follow the system theme. Dark mode is the default.

## Automatic selection and diagnostics · 1.5.0

Open **Diagnostika zařízení** for device identity, detected OS, access and recommended control. **Nastavení baterie telefonu** opens Android battery settings. OS identification uses visible system packages and build information. Hidden identifiers may leave the distribution unknown.

Under **Způsob řízení**, select **Automatika** and review the preview before saving. Direct control requires verified access. On the Note8, tap **Ověřit přístup** in diagnostics to check access. Authorize su only if intended. Once saved, the plug and direct control never silently switch to each other. Switch manually and verify power.

![Automatic selection order](docs/auto.svg)

**Pixel with GrapheneOS** may hide the charge limit setting. Without a plug, Auto then monitors 80% and marks the switch state as unknown. A powered phone above 80% triggers an alert. A lower custom threshold still prompts manual disconnection at that level. When the setting is visibly off, Auto uses profile alerts instead. Select **Dohled nad 80 %** for manual monitoring on any model. Being plugged in without charging does not prove bypass operation.

**Failures** • Lost Note8 access triggers a warning. At the next check the app compares phone power with the previous plug command. This indirect check cannot distinguish an unplugged cable from a failed switch.

## What's new in 1.4.0

The app detects the manufacturer, model and Android version, lists supported controls and follows the system light or dark theme. Monitoring works on stock Android, GrapheneOS and LineageOS without Play services. Pixel monitoring needs no root and leaves system limits unchanged.

- **Meze nabíjení** provides separate low and high sliders. Adjust them in 1% steps, at least two percentage points apart. Tap **Uložit změny** to save. Picking a profile alone does not enable direct control.
- **Historie** shows a charge graph over 24 hours, 7 days or 30 days and the latest 150 readings within that window. Temperature, charging state, current and estimated battery power stay on the device. Power is calculated from battery current and voltage, not wall power. A dash means unavailable. Older versions collected no history.
- **Note8** checks access explicitly, reports failed attempts and verifies both the switch and Android charging state during a pause.

![Switch-on and switch-off levels for all four profiles](docs/profiles.svg)

## Setup

1. Install the APK, open the app and allow notifications. On GrapheneOS allow network access for updates and smart plug control.
2. Pick **Stálý provoz** for stationary use, **Každý den** for daily use, **Rezerva** for longer power outages or **Server 24/7** for a 45–60% window.
3. Choose a control method below. Tap **Zapnout dohled** (start monitoring) or **Uložit změny** (save changes). Check the last reading time, then verify monitoring resumes after a restart.

![Illustrated setup for selecting a profile, starting monitoring and enabling updates](docs/setup.svg)

| Control | Settings and behavior |
|---|---|
| Alerts, including Pixel | Choose **Pouze upozornění**. You receive alerts and switch power manually. |
| Smart plug | Choose **Chytrá zásuvka** and enter the HTTPS webhook from the [setup guide](docs/plug.md). Use a dedicated charger outlet. |
| Experimental direct control | Only for a Galaxy Note8 greatlte running Android 13 with batt_slate_mode and switch access. Leave the URL empty and tap **Ověřit a zapnout automatiku Note8**. Granting su gives this app full root access. ADB debugging alone is insufficient. |

**Temporary Note8 access** expires on reboot. If an administrator explicitly assigns the driver group to the app UID before upgrading a legacy active alerts-only configuration without a webhook, the upgrade activates direct control once. Stop monitoring and reboot before uninstalling to prevent UID reuse. After restarting, app-level su or a renewed grant is required. “Pouze upozornění” means alerts only.

The low threshold requests power on. The high threshold requests power off. Between them the previous state is retained. At 40 °C the app requests a pause until 36 °C, then applies the profile again. Checks run roughly every 15 minutes. Direct mode listens for battery changes and checks every 30 seconds while the service runs. Android may defer checks.

**Before leaving a device unattended**, test a full cycle, a reboot and network loss. A paused Note8 runs on battery and may fully discharge if permissions are lost. Tap **Vypnout dohled** (stop monitoring) and verify charging before uninstalling or revoking root. Keep manufacturer safeguards enabled. The app cannot guarantee protection from damage.

## GitHub updates
 
Since 1.4.1, the installed and last retrieved versions are shown separately. Background results refresh the screen. The app resolves main via the GitHub API and fetches metadata and APK from that same commit. If the API is unavailable it falls back to the main branch.

Starting with 1.4.0, tap **Povolení instalace aktualizací**, allow Battery Saver as an installation source in Android, return and tap **Zkontrolovat aktualizace** (check now). Upgrade older versions once using the APK above.

Automatic checks default to every six hours, independently of monitoring. Clear the checkbox under **Aktualizace z GitHubu** to disable them. Android may require confirmation through a notification. Updates need a higher versionCode in update.json on main, a matching APK SHA-256, the same package name and the installed signing identity. Source-only commits do not trigger installation.

GitHub receives version checks and APK requests. Battery readings stay off GitHub. An optional webhook receives only a command. No Google Play services required.

[Build and release](docs/build.md) · [Česky](README.md)

## Authors & Credits

- **Robert Benedikt** – Project creator, architecture, requirements and maintainer.
- **OpenAI Codex (GPT-6)** – AI-assisted software development, implementation, security review, testing and documentation.

*This project was developed through collaboration between Robert Benedikt and OpenAI Codex.*
