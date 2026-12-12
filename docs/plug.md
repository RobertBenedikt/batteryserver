# Home Assistant

[Česky](../README.md) · [English](../README.en.md) · [YAML](../zasuvka.yaml)

## CZ

Do editoru YAML nové automatizace vložte šablonu. Všude nahraďte `switch.nabijecka` svou zásuvkou a hodnotu `webhook_id` náhodným tajným ID, například výstupem `openssl rand -hex 32`. Uložte a zapněte automatizaci. V telefonu v místní síti zadejte `https://vas-server:8123/api/webhook/TAJNE_ID` s platným certifikátem. Adresu uchovejte v soukromí. Aplikace ji ukládá do vlastních předvoleb. Uložením odešlete první povel.

Při 65–70 % vyzkoušejte Stálý provoz pro vypnutí a Rezervu pro zapnutí. Zkontrolujte skutečný stav a vraťte požadovaný profil. HTTP úspěch nepotvrzuje sepnutí. Hodinu po posledním povelu off nebo hold šablona při ztrátě spojení zapne zásuvku. Po hot ji nechá vypnutou. Restart Home Assistantu může časovač zrušit. Ukončení dohledu v telefonu časovač nezastaví. Při ukončení vypněte také automatizaci.

## EN

Paste the template into the YAML editor of a new automation. Replace every `switch.nabijecka` with the dedicated plug entity and set `webhook_id` to a random secret such as the output of `openssl rand -hex 32`. Save and enable it. On the local network enter `https://your-server:8123/api/webhook/SECRET_ID` with a trusted certificate. Keep the URL private. The app stores it in private preferences. Saving sends the first command.

At 65–70% try Stationary to turn off and Reserve to turn on. Verify actual power, then restore your preferred profile. HTTP success does not confirm switch state. If contact is lost, the template turns power on one hour after the last off or hold command. It stays off after hot. Restarting Home Assistant may cancel the timer. Stopping phone monitoring leaves the timer running, so also disable the automation when finished.
