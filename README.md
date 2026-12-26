# Battery Saver

![Developed with OpenAI Codex](https://img.shields.io/badge/Developed_with-OpenAI_Codex-412991?logo=openai&logoColor=white)

**[Stáhnout APK · Download APK](https://raw.githubusercontent.com/RobertBenedikt/batteryserver/refs/heads/main/BatterySaver.apk?version=12)** · [English guide](README.en.md) · [SHA-256](update.json) · Android 8+ · CZ UI

**Robert Benedikt** · Nezávislý komunitní projekt.

> [!IMPORTANT]
> **Přímé zapínání a vypínání nabíjení v telefonu obvykle vyžaduje ROOT.** Na podporovaném Galaxy Note8 (greatlte, Android 13) jsme ověřili automatické zastavení nabíjení i po restartu s **Magiskem** a trvale povoleným přístupem superuživatele (su) pro Battery Saver. Samotné ladění ROOT přes ADB aplikaci trvalý přístup nezajistí. Magisk je jedna z možností správy rootu. Ani root sám nezaručuje podporu jiného telefonu.
>
> **Bez ROOT** fungují měření, historie, upozornění a ovládání chytré zásuvky přes Home Assistant. Na Pixelu s GrapheneOS aplikace hlídá překročení 80 %. Nabíjení řídí systém.

Battery Saver hlídá stav baterie a teplotu telefonů, které zůstávají dlouho na nabíječce. Hodí se třeba pro domácí server nebo nástěnný panel. Navazuje na aplikaci batteryserver. Při aktualizaci ji neodinstalovávejte, aby zůstalo uložené nastavení.

## Nový přehled ve verzi 2.0

- **Přehled** ukazuje stav nabití, teplotu, proud a napětí. Na kartě profilu uvidíte uložené meze a způsob řízení.
- **Upravit profil a meze** otevře samostatnou stránku. Zvolte **Profil → Vlastní → Meze nabíjení** a upravte oba posuvníky. V části **Další nastavení** najdete způsob řízení, ověření Note8 a adresu pro Home Assistant.
- **Historie** otevře záznamy baterie. V **Nastavení** jsou aktualizace, diagnostika a přepínač pro světlý a tmavý motiv podle systému. Výchozí motiv je tmavý.

## Automatika a diagnostika · 1.5.0

Otevřete **Diagnostika zařízení**. Uvidíte model, rozpoznaný systém, dostupná oprávnění a doporučený způsob řízení. **Nastavení baterie telefonu** otevře nastavení Androidu. Systém se rozpoznává podle dostupných systémových balíčků a údajů o sestavení. Pokud je Android skryje, přesná distribuce zůstane neurčená.

V části **Způsob řízení** vyberte **Automatika** a zkontrolujte náhled před uložením. Přímé řízení vyžaduje ověřený přístup. Na Note8 lze v diagnostice zvolit **Ověřit přístup**. Pokud používáte správce root, povolte su jen po vlastním rozhodnutí. Po uložení se přímé řízení a zásuvka samy navzájem nepřepínají. Změnu proveďte ručně a zkontrolujte napájení.

![Pořadí výběru regulace](docs/auto.svg)

**Pixel s GrapheneOS** může aplikaci skrýt stav limitu. V tom případě automatika bez zásuvky sleduje 80 % a přizná neověřený stav. Telefon s připojeným napájením nad 80 % vyvolá upozornění. Při nižší vlastní mezi přijde výzva k ručnímu odpojení už na ní. Zjištěný vypnutý limit znamená v automatice pouze profilová upozornění. Ruční dohled nad 80 % lze vybrat na každém modelu. Připojení bez nabíjení samo nepotvrzuje přímé napájení mimo baterii.

**Chyby** • Po ztrátě ověřeného přístupu Note8 aplikace hlásí problém. U zásuvky porovná při další kontrole napájení telefonu s minulým povelem. Jde o nepřímou kontrolu, která nerozliší vytažený kabel od selhání zásuvky.

## Novinky 1.4.0

Aplikace rozpozná výrobce, model a verzi Androidu. Zobrazí dostupné možnosti řízení a přizpůsobí barvy systémovému motivu. Na běžném Androidu, GrapheneOS a LineageOS funguje dohled bez služeb Google. Na Pixelu nevyžaduje root a nemění systémové limity.

- **Meze nabíjení** mají od verze 1.5.1 dva posuvníky. Dolní a horní mez nastavíte po 1 % s odstupem alespoň dvou procentních bodů. Volbu potvrďte tlačítkem **Zapnout dohled** nebo **Uložit změny**. Výběr pásma sám o sobě nezapne přímé řízení.
- **Historie** zobrazí graf nabití za 24 hodin, 7 nebo 30 dní a posledních 150 měření ve zvoleném období. Teplota, stav, proud a výkon zůstávají v telefonu. Výkon je odhad z napětí a proudu baterie, nikoli spotřeba ze zásuvky. Nedostupné hodnoty označuje pomlčka. Starší verze historii nesbíraly.
- **Note8** má samostatné ověření práv. Pokud přístup chybí, aplikace oznámí chybu. Při pauze kontroluje přepínač a stav hlášený Androidem.

![Čtyři režimy a jejich meze zapnutí a vypnutí](docs/profiles.svg)

## První spuštění

1. Nainstalujte APK, otevřete aplikaci a povolte oznámení. Na GrapheneOS ponechte síťový přístup, pokud chcete aktualizace nebo řízení zásuvky.
2. Vyberte **Stálý provoz** pro trvalé připojení, **Každý den** pro běžné používání, **Rezerva** pro delší provoz při výpadku proudu nebo **Server 24/7** pro pásmo 45–60 %.
3. Vyberte způsob řízení podle tabulky. Stiskněte **Zapnout dohled** nebo **Uložit změny**. Ověřte čas poslední kontroly a po restartu zkontrolujte, že dohled pokračuje.

![Schéma ovládání od výběru režimu po povolení aktualizací](docs/setup.svg)

| Způsob | Nastavení a chování |
|---|---|
| Upozornění, včetně Pixelu | Zvolte **Pouze upozornění**. Telefon upozorní na překročení mezí. Nabíjení ovládáte sami. |
| Chytrá zásuvka | Zvolte **Chytrá zásuvka** a vložte HTTPS webhook podle [návodu](docs/plug.md). Použijte zásuvku vyhrazenou pro nabíječku. |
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

## Autoři a poděkování

- **Robert Benedikt** – Tvůrce a správce projektu, architektura a požadavky.
- **OpenAI Codex (GPT-6)** – Vývoj softwaru s podporou AI, implementace, bezpečnostní kontrola, testování a dokumentace.

*Projekt vznikl ve spolupráci Roberta Benedikta a OpenAI Codex.*

### Podpis EntryTax · 26. 12. 2026

Položka O aplikaci zobrazuje „Powered with ❤️ EntryTax s.r.o.“. Ověřena kompilace zdrojů proti Android SDK 35. Změna bude dostupná po příštím vydání APK.
