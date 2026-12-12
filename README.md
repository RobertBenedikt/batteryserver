# Battery Saver

**[Stáhnout APK · Download APK](https://raw.githubusercontent.com/RobertBenedikt/batteryserver/refs/heads/main/BatterySaver.apk?version=7)** · [English guide](README.en.md) · [SHA-256](update.json) · Android 8+ · CZ UI

Battery Saver hlídá stav baterie a teplotu telefonů, které zůstávají dlouho na nabíječce. Hodí se třeba pro domácí server nebo nástěnný panel. Navazuje na aplikaci batteryserver. Při aktualizaci ji neodinstalovávejte, aby zůstalo uložené nastavení.

![Čtyři režimy a jejich meze zapnutí a vypnutí](docs/profiles.svg)

## První spuštění

1. Nainstalujte APK, otevřete aplikaci a povolte oznámení. Na GrapheneOS ponechte síťový přístup, pokud chcete aktualizace nebo řízení zásuvky.
2. Vyberte **Stálý provoz** pro trvalé připojení, **Každý den** pro běžné používání, **Rezerva** pro delší provoz při výpadku proudu nebo **Server 24/7** pro pásmo 45–60 %.
3. Vyberte způsob řízení podle tabulky. Stiskněte **Uložit a spustit kontrolu**. Ověřte čas poslední kontroly a po restartu zkontrolujte, že dohled pokračuje.

![Schéma ovládání od výběru režimu po povolení aktualizací](docs/setup.svg)

| Způsob | Nastavení a chování |
|---|---|
| Upozornění, včetně Pixelu | Přímé řízení nechte vypnuté a adresu prázdnou. Telefon upozorní na překročení mezí. Nabíjení ovládáte sami. |
| Chytrá zásuvka | Vložte HTTPS webhook podle [návodu](docs/plug.md). Použijte zásuvku vyhrazenou pro nabíječku. |
| Přímé řízení, experimentální | Pouze Note8 greatlte s Androidem 13, dostupným batt_slate_mode a správcem root pro aplikace. Zaškrtněte **Přímé řízení Note8**, ponechte prázdnou adresu. Oprávnění su dává aplikaci plný root. Ladění ADB samo nestačí. |

Na dolní mezi se má nabíjení zapnout, na horní vypnout. Uvnitř pásma se stav zachovává. Od 40 °C se požaduje pauza, při poklesu na 36 °C se znovu uplatní pravidla režimu. Kontroly probíhají přibližně po 15 minutách. Přímý režim sleduje změny baterie a za běhu služby kontroluje stav po 30 sekundách. Android může kontroly odložit.

**Před bezobslužným provozem** vyzkoušejte celý cyklus, restart a ztrátu sítě. Pozastavený Note8 čerpá energii z baterie a při ztrátě oprávnění se může vybít. Před odinstalací nebo odebráním rootu stiskněte **Vypnout dohled** a ověřte, že nabíjení pokračuje. Ponechte zapnuté ochrany výrobce. Aplikace nezaručuje ochranu před poškozením.

## Aktualizace z GitHubu

Od verze 1.3.2 otevřete **Povolení instalace aktualizací**, povolte Battery Saver jako zdroj, vraťte se a stiskněte **Zkontrolovat aktualizace**. Pokud máte starší verzi, nejdřív jednou nainstalujte APK výše.

Kontrola je výchozím nastavením zapnutá každých šest hodin nezávisle na dohledu. Vypnete ji samostatným políčkem. Android může vyžádat potvrzení v oznámení. Aplikace přijme pouze vyšší versionCode ze souboru update.json na větvi main, se shodným SHA-256 souboru, názvem balíčku a podpisem instalované aplikace. Změna samotných zdrojových kódů instalaci nespustí.

Aplikace kontaktuje GitHub pro kontrolu verze a stažení APK. Neposílá tam stav baterie. Volitelný webhook přijímá pouze povel. Rozhraní je české, služby Google Play nejsou potřeba.

[Postup sestavení a vydání](docs/build.md) · [English](README.en.md)
