# Battery Saver

**[Stáhnout APK · Download APK](https://raw.githubusercontent.com/RobertBenedikt/batteryserver/refs/heads/main/BatterySaver.apk?version=9)** · [English guide](README.en.md) · [SHA-256](update.json) · Android 8+ · CZ UI

Battery Saver hlídá stav baterie a teplotu telefonů, které zůstávají dlouho na nabíječce. Hodí se třeba pro domácí server nebo nástěnný panel. Navazuje na aplikaci batteryserver. Při aktualizaci ji neodinstalovávejte, aby zůstalo uložené nastavení.

## Novinky 1.4.0

Aplikace rozpozná výrobce, model a verzi Androidu. Zobrazí dostupné možnosti řízení a přizpůsobí barvy systémovému motivu. Na běžném Androidu, GrapheneOS a LineageOS funguje dohled bez služeb Google. Na Pixelu nevyžaduje root a nemění systémové limity.

- **Vlastní meze** umožňují nastavit dolní i horní hranici od 1 do 100 % s odstupem alespoň dvou bodů. Výběr pásma sám o sobě nezapne přímé řízení.
- **Historie baterie a odběru** zobrazí graf nabití za 24 hodin, 7 nebo 30 dní a posledních 150 měření ve zvoleném období. Teplota, stav, proud a výkon zůstávají v telefonu. Výkon je odhad z napětí a proudu baterie, nikoli spotřeba ze zásuvky. Nedostupné hodnoty označuje pomlčka. Starší verze historii nesbíraly.
- **Note8** má samostatné ověření práv. Pokud přístup chybí, aplikace oznámí chybu. Při pauze kontroluje přepínač a stav hlášený Androidem.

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
| Přímé řízení, experimentální | Pouze Note8 greatlte s Androidem 13, dostupným batt_slate_mode a přístupem k přepínači. Ponechte prázdnou adresu a klepněte na **Ověřit a zapnout automatiku Note8**. Oprávnění su dává aplikaci plný root. Ladění ADB samo nestačí. |

**Dočasné oprávnění Note8** platí jen do restartu. Pokud správce výslovně přidělí skupinu přepínače UID aplikace před přechodem ze staré verze s aktivními upozorněními bez webhooku, aplikace při první takové aktualizaci zapne automatiku. Před odinstalací vypněte dohled a restartujte telefon, aby oprávnění nemohla zdědit jiná aplikace. Pro obnovu po restartu je zapotřebí funkční su pro aplikace nebo nové přidělení přístupu. Stav „pouze upozornění“ znamená, že se nabíjení samo nevypne.

Na dolní mezi se má nabíjení zapnout, na horní vypnout. Uvnitř pásma se stav zachovává. Od 40 °C se požaduje pauza, při poklesu na 36 °C se znovu uplatní pravidla režimu. Kontroly probíhají přibližně po 15 minutách. Přímý režim sleduje změny baterie a za běhu služby kontroluje stav po 30 sekundách. Android může kontroly odložit.

**Před bezobslužným provozem** vyzkoušejte celý cyklus, restart a ztrátu sítě. Pozastavený Note8 čerpá energii z baterie a při ztrátě oprávnění se může vybít. Před odinstalací nebo odebráním rootu stiskněte **Vypnout dohled** a ověřte, že nabíjení pokračuje. Ponechte zapnuté ochrany výrobce. Aplikace nezaručuje ochranu před poškozením.

## Aktualizace z GitHubu
 
Od 1.4.1 jsou verze v telefonu a poslední verze načtená z GitHubu zobrazeny odděleně. Výsledek se obnovuje i po kontrole na pozadí. Aplikace se přes GitHub API dotáže na poslední commit větve main a načítá popis vydání i APK ze stejného commitu. Při nedostupnosti API zkusí soubory větve main.

Od verze 1.4.0 otevřete **Povolení instalace aktualizací**, povolte Battery Saver jako zdroj, vraťte se a stiskněte **Zkontrolovat aktualizace**. Pokud máte starší verzi, nejdřív jednou nainstalujte APK výše.

Kontrola je výchozím nastavením zapnutá každých šest hodin nezávisle na dohledu. Vypnete ji samostatným políčkem. Android může vyžádat potvrzení v oznámení. Aplikace přijme pouze vyšší versionCode ze souboru update.json na větvi main, se shodným SHA-256 souboru, názvem balíčku a podpisem instalované aplikace. Změna samotných zdrojových kódů instalaci nespustí.

Aplikace kontaktuje GitHub pro kontrolu verze a stažení APK. Neposílá tam stav baterie. Volitelný webhook přijímá pouze povel. Rozhraní je české, služby Google Play nejsou potřeba.

[Postup sestavení a vydání](docs/build.md) · [English](README.en.md)
