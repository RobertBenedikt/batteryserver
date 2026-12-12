# Battery Saver

**[Download APK](https://raw.githubusercontent.com/RobertBenedikt/batteryserver/refs/heads/main/BatterySaver.apk?version=7)** · [Česky](README.md) · [SHA-256](update.json) · Android 8+ · Czech interface

Monitor charge level and temperature on an Android phone that stays plugged in for weeks, such as a home server or wall panel. Battery Saver updates the former batteryserver app in place. Keep it installed to preserve settings.

![Switch-on and switch-off levels for all four profiles](docs/profiles.svg)

## Setup

1. Install the APK, open the app and allow notifications. On GrapheneOS allow network access for updates and smart plug control.
2. Pick **Stálý provoz** for stationary use, **Každý den** for daily use, **Rezerva** for longer power outages or **Server 24/7** for a 45–60% window.
3. Choose a control method below. Tap **Uložit a spustit kontrolu** (save and start monitoring). Check the last reading time, then verify monitoring resumes after a restart.

![Illustrated setup for selecting a profile, starting monitoring and enabling updates](docs/setup.svg)

| Control | Settings and behavior |
|---|---|
| Alerts, including Pixel | Leave direct control unchecked and the URL empty. You receive alerts and switch power manually. |
| Smart plug | Enter the HTTPS webhook from the [setup guide](docs/plug.md). Use a dedicated charger outlet. |
| Experimental direct control | Only for a Galaxy Note8 greatlte running Android 13 with batt_slate_mode and an app root manager. Check **Přímé řízení Note8** and leave the URL blank. Granting su gives this app full root access. ADB debugging alone is insufficient. |

The low threshold requests power on. The high threshold requests power off. Between them the previous state is retained. At 40 °C the app requests a pause until 36 °C, then applies the profile again. Checks run roughly every 15 minutes. Direct mode listens for battery changes and checks every 30 seconds while the service runs. Android may defer checks.

**Before leaving a device unattended**, test a full cycle, a reboot and network loss. A paused Note8 runs on battery and may fully discharge if permissions are lost. Tap **Vypnout dohled** (stop monitoring) and verify charging before uninstalling or revoking root. Keep manufacturer safeguards enabled. The app cannot guarantee protection from damage.

## GitHub updates

Starting with 1.3.2, tap **Povolení instalace aktualizací**, allow Battery Saver as an installation source in Android, return and tap **Zkontrolovat aktualizace** (check now). Upgrade older versions once using the APK above.

Automatic checks default to every six hours, independently of monitoring. Clear the checkbox under **Aktualizace z GitHubu** to disable them. Android may require confirmation through a notification. Updates need a higher versionCode in update.json on main, a matching APK SHA-256, the same package name and the installed signing identity. Source-only commits do not trigger installation.

GitHub receives version checks and APK requests. Battery readings stay off GitHub. An optional webhook receives only a command. No Google Play services required.

[Build and release](docs/build.md) · [Česky](README.md)
