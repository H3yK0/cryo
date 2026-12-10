# Changelog

**English** · [Português](docs/CHANGELOG.pt-BR.md)

## 2.0 — a calculator in every amount field, "Owed to me", your own icons and an animated Learn Cryo

**Fixes first**
- **Bills no longer freezes** (issue #15): Plan › Bills and the bell on Home open right away. Cryo used to ask Android's secure keystore about each recent entry while drawing the screen; now it does that in the background, once per description
- **Backups you can trust.** The single backup file is never left without a complete copy:
  - in a folder, the new file is written beside the old one and read back before it replaces it;
  - in the cloud, a copy of what was there stays on your phone until the new file is read back whole.

  If something else changed the file (another phone, an upload cut in the middle), Cryo pauses that destination and asks you, with "Check and decide", instead of writing over it. You can also "Save a copy" of what it kept. A password-protected file cut in the middle is called damaged, never "another password". Backups and spreadsheets saved by hand only say "saved" after Cryo reads them back. Old copies in a folder are only deleted when Cryo can prove from their content that it wrote them
- **"Hide amounts" hides more**: the line of a card bill paid in part, the six-month bars and the heat calendar in Insights (also for the screen reader), the month overview with "Move budget", and the three blocks at the top of Bills
- **An archived account never pays anything**: payment sheets, "I paid" in Upcoming, the notification buttons and card bills said in a phrase always use an account you still use
- **Smaller fixes**:
  - amounts in Arabic stay on one line;
  - the budget block shows the whole chance of going over;
  - the calendar shows the full date (in Portuguese the year was cut off);
  - a goal has one amount per month: the same in its sheet, in "Save" and in the forecast, and it no longer changes after you save this month's part;
  - bill suggestions ("Yes, this one", "Merge") check again before saving;
  - importing and undoing an import save all or nothing;
  - only a ticked line claims the other side of a transfer;
  - the emoji field only takes an emoji;
  - "Make it a bill" in Simulate purchases shows the total and the difference before you save;
  - changing only the layout of a screen now triggers the automatic backup;
  - menu paths in messages use the real screen names in Japanese, Chinese and Hindi.

**New**
- **A calculator in every amount field**: the small button in the corner opens Cryo's own calculator keys, with the sum you typed and the result as you go ("32.50 + 18.90" gives "$51.40"); "Use $51.40" puts it in the field. Multiplication and division come first, and percentages work like on your phone (100 + 10% = 110)
- **"Owed to me"** (issue #3): Plan › Debts now has "I owe | Owed to me". Each person shows how much is left to receive and what you agreed, with "Received", "Lent more" and "Update balance", each with undo.
  - Lending is not spending, and being paid back is not income: neither counts in what went out, what came in or the budgets. They have a line of their own at the end of the month, and "To receive" shows in your net worth.
  - In the entry form, money going out of an account can become "Lent", and money coming in can become "Paid back to me".
  - Database version 7 and backup version 3. Older backups still open, and older versions of Cryo refuse the new backup with the usual message.
- **Your icons**: 84 icons in 10 groups ("Change the icon" in each category), or **any emoji from your keyboard**, painted in the category colour. **15 suggested categories** in Settings › Categories, each with + and undo; new installs start with them
- **Learn Cryo, animated**: 11 lessons now play a short film made with Cryo's own screens. A finger taps, the camera zooms in on what matters, and each step has a caption.
  - It uses your own data. When something is missing, sample data fills the gap only in memory, and nothing is saved.
  - Pause, go back a step or "Watch again". On the tip of the day, "Show me how" plays it and "Take me there" opens the feature.
  - Three new lessons: the calculator, Simulate purchases and "Owed to me".
  - With animations off or a screen reader on, the steps stand still, with "Previous" and "Next".

## 1.9 — changes that show up right away, simulate a purchase, notes and Plan in five parts

**Fixes first** (found while testing 1.8; several came from older versions)
- **Changes show up right away.** A setting, the language, the currency or "Hide amounts": the whole app now follows at once, with no need to leave the screen, clear the cache or force-stop Cryo. Each setting now has a single source, and every open screen hears about the change
- **The language follows you**, whether you change it in Cryo, on the phone or on the app language page of Android 13+: Cryo's sentences, the notification channels, the widget and the shopping-mode notification change together
- **The keyboard no longer covers what you type** (issue #10): "Log with a phrase" at the end of Home and every list with a text field make room for it
- **The cash wallet never goes negative.** It works like the wallet in your pocket: money in adds, money out subtracts. If more went out than was recorded, it shows zero and its statement marks what was not recorded; editing the account fixes it through the starting balance or with a "Balance adjustment" dated today
- **Importing**: a file with no transactions (only the column names) now explains how to export it again instead of trapping you in "Choose columns"; "Choose columns" now shows the optional ID; and the reading report of a file that could not be read carries the beginning of the file (anonymised in the anonymous version), so a PDF or OFX that fails can be fixed
- **The reminder time**: the sheet opens with the clock ready, the suggestions only move the clock and nothing is saved before "Save"; any hour and minute, on a 12- or 24-hour clock following your language
- "Hide amounts" now also hides the amounts in Cryo's sentences in Alerts and in the highlight on Home; the first sound now plays; and the notification permission notice goes away as soon as you come back from Android's settings

**New**
- **Simulate purchases**: write down one or more purchases you are thinking about (on a card or from an account, in full or in installments, this month or up to two years ahead) and see right away whether they fit in the end of the month: "It fits: at the end of December, $200 is left" or "It doesn't fit… In 3 installments on the card, it fits". "How I got to this number" shows each month with and without the purchases, the budgets, the card bills and how much more the installments cost. Nothing is saved; when you decide, "Add entry" or "Make it a bill" opens the form already filled in. It is the "Simulate" shortcut on Home, right after "Add", and a button in Plan › Budgets
- **Notes on entries** (issue #12): "Add a note" in the quick entry sheet; in the Activity, an entry with a note shows a small note icon and the start of the note
- **Middle bar button** (issue #11): in Settings › Appearance, choose Voice (as always: tap to talk, hold to type) or Type (+): tap to type, hold to talk
- **Transfers between your own accounts when importing**: a line that looks like money going to (or coming from) another of your accounts asks "Did this go to your X account?". With "Yes" it becomes a transfer, which counts neither as spending nor as income; if the other side was already in Cryo, it becomes that transfer instead of a second entry. Your answer is remembered for the next statements, kept only as a coded fingerprint, never as the document number itself
- **Plan in five parts**: Budgets · Bills · Goals · Investments · Debts, in a row of rounded square boxes. Investments and Debts moved there from the Wallet, which keeps Net worth, Accounts and Cards; the Net worth lines take you to the right part, and Back brings you back

## 1.8 — your colours, holidays, a widget in a new style and the Back button with memory

**Your colours**
- **Theme colour**, in Settings › Appearance: 10 ready colours (Ice, the usual blue, plus Ocean, Mint, Forest, Lavender, Plum, Pink, Coral, Amber and Graphite), your **wallpaper colours** (Android 12+) or **a colour of your own**, picked by hue and intensity, with a light and dark preview right away. The whole app follows it, including the lock screen, the welcome and the illustrations. Text always stays readable, and the green and red of money, the alerts and the heat calendar keep their colours, because they carry meaning
- **The icon follows the colour**: each ready colour has its own Cryo icon, switched when you leave the app (Android may remove the home-screen shortcut for a moment; Cryo warns you). You can turn this off
- **App animations** has its own switch now, separate from the holiday animations

**Holidays** (Christmas from December 1 to 26, New Year from December 27 to January 6, in every language)
- Light **decorations** at the top of Home: pine trees, sweets and presents at Christmas; hearts, hugs and presents at New Year
- **Santa with his sleigh** crosses the top of Home now and then (at most twice a day, at random times) and **fireworks** go off the first time you open the app each day at New Year, with very soft bells and pops
- Each part has its own switch in Settings › Appearance › Holidays, and "See how it looks" shows them any day. A **seasonal icon** is optional (it starts off)

**Widget in a new style**
- Inspired by the Samsung weather widget: a gradient in your theme colour, the big number at the top, the Cryo mark beside it and a second number below (how much you can spend per day, or the next bill). New designs for 2×1, 2×2, 4×1, 4×2 and 4×4

**Smaller things**
- **The money flow has a third view, Pie**, with the spending by category (the separate block is gone); tapping a slice opens its transactions
- **Add a credit card from inside an account**: it already comes set to pay its bill from that account
- **"How will I end the year?"** no longer grabs your finger while you scroll: tap "Move the chart" (the little moving finger) to drag and pinch, and "Done" to lock it again
- **Support Cryo** now offers GitHub Sponsors and Buy Me a Coffee
- **Learn Cryo** and "How to use Cryo" became one item: the tour is inside it
- **Privacy mode works without the app lock** too

**Fixes**
- Back had no memory: after tapping a part of the money flow (which opens the Activity), Back went straight to Home instead of returning to Insights. It now follows the way you came
- Scrolling over the year chart moved the chart and stopped the scrolling

## 1.7 — a home-screen widget, a lock you can tune, swipe between tabs and screens you arrange

**Lock and privacy** (requested by users, issues #6 and #7)
- **Lock again after the time you choose**, in Settings › Privacy and security: Immediately, after 1, 5 or 15 minutes away from Cryo (1 minute is still the default). "Immediately" asks every time you come back, even after the screen turns off. Coming back from something Cryo itself opened (picking a file to import or restore, the browser for the voice model, sharing) has 5 minutes of grace, so an import is not cut in half
- **Privacy mode**: with the lock on, screenshots, screen recordings and screen sharing of Cryo come out black, like in banking apps. It starts off; on Android 12 or earlier this protection is always on together with the lock

**Home-screen widget**
- **Your Cryo numbers on the home screen, at any size**: small shows one number, medium adds a line, large shows everything you chose and an "Add" button. It arranges itself as you resize it
- **You choose what it shows**: the main number (End of month, Balance in accounts, what's left of the Overall budget or Net worth) and the lines below (Upcoming bills, Budgets, Goals, the "Add" button). Each widget has its own choice; touch and hold the widget to edit it again (Android 12+)
- The same numbers as the app, refreshed as soon as something changes. Tapping opens Cryo, which still asks to unlock; "Add" opens typing an entry. The widget shows the amounts even with the lock or "Hide amounts" on: it sits in plain sight on your home screen
- In Cryo's look, with rounded corners and your theme colours (your wallpaper's on Android 12+), light and dark, in your language and currency

**Move around faster**
- **Swipe left or right** to go to the next tab, and between Budgets, Bills and Goals in Plan. The edges of the screen stay with Android's back gesture, and lists and charts that move sideways keep working as before
- **Arrange each screen**: at the end of Home, Insights, Plan and Wallet, "Arrange this screen" lets you hold and drag blocks into the order you want and hide the ones you don't use (at least one stays visible). On Home, the tiles too. "Reset to default" undoes it, and your arrangement goes with your backups

**Insights** (requested by users)
- **Financial health always on top**, in any month you choose (the score is about now, not about the chosen month)
- **The money flow in one box**, with In, Out and Left and two views to choose from, **Bars** or **Funnel**. The funnel is now a real funnel, raised: it starts with the month's money and narrows as each part goes out, down to what was left, with where the money came from on top. Cryo remembers your view
- **Tap to see the transactions**: in either view, tapping a part opens the Activity filtered by that category in that month. Investments open the Wallet, Goals open Plan › Goals, Borrowed money opens Debts and "Other categories" opens the month's expenses
- **The heat calendar in temperature colours**: blues on days of little spending, then yellow, orange and red as spending grows, compared with your own typical day of that month; the same colours in light and dark mode, whatever your wallpaper

**Fixes**
- After the first unlock the app stayed open: leaving and coming back quickly, or turning the screen off and on, never asked again (issue #6). Now it follows the time you chose
- On Android 13 or newer there was no way to keep screenshots and recordings from showing your data (issue #7): privacy mode does it
- Voice could close the app when the recognised text had an unusual line break in it
- The heat calendar showed the weekday initials in Portuguese in every language
- With "Hide amounts" on, the money flow drawing still showed the total, and the screen reader read every amount
- Every screen is now opened automatically before each release with no data, with sample data, with hidden amounts, in dark mode, in Arabic and with text at 200%, so a crash is caught before it reaches you

## 1.6 — a new look, the real end of the month, four new languages and the year ahead

**A new look, calmer and easier to scan** (requested by users)
- **Home made of tiles**: the month in a wide card in the colour of the result, with how much is left per day; your cards, accounts, budgets, debts, investments and goals in two columns of tiles, each with one number and one short line; the latest entries below
- **Alerts center**: a **bell** on Home shows how many important alerts are new. Inside, three groups in soft priority colours: Needs attention, In the next few days and Cryo noticed. Each alert opens the right screen, and nothing is said twice. Home shows **at most one highlight**, the most important new one; × dismisses it, and the bell keeps the rest
- **Soft priority colours**: pink for alert, peach for attention, mint for good and ice blue for information — only where something needs you, so it stands out, with the same depth as before
- **Less to read**: explanations start closed behind a small arrow
- **Insights**: the end of the month first, the last 6 months right below, "How will I end the year?", financial health, the money flow in blocks (in, out and left; where it came from and where it went, with bars — the flow drawing is one tap away) and the top 4 categories
- **Plan**: an **Overall budget**, how much of your income you can spend this month (Cryo suggests your regular income minus what goes to goals, and you change it; it shows how much of it the category budgets already split, and warns when they add up to more). Budgets and goals as tiles; bills with three blocks on top (to pay, paid, month total), paid ones folded away and "Recurring" at the end; the goals forecast now lives in Plan › Goals
- **Settings by type**: profile, appearance, language and currency, security and privacy (including protecting backups), reminders, entries (main account in a sheet, categories), voice (one line that opens Settings › Voice) and your data; "Erase all data" stands alone


**Voice model outside the app** (so Cryo can be on F-Droid, and the app shrank from about 65 MB to about 9 MB)
- The first time you tap the microphone, Cryo explains and opens your browser on the model file (the same one that came inside Cryo up to 1.5). Then pick the file you downloaded: Cryo copies it to its private folder and only accepts one of the six official Whisper models, checking its size and SHA-256. Settings › Voice › Voice model shows the model in use, lets you pick another or remove it. Cryo still has no internet permission — your browser does the download
- Without a model, voice uses your phone's own offline recogniser

**The real end of the month**
- The end-of-month number is now **income minus expenses**, with only what already happened and what is fixed — **nothing estimated**. Income: what came in plus the regular income still to come (income bills, scheduled income and the salary Cryo recognises from your history, at its usual amount). Expenses: bills (paid and to pay), goals and investments (saved this month, plus what is left to save this month for goals with a deadline), debts and instalments, variable expenses already spent and scheduled payments. As expenses come in, the number goes down
- It is the same on Home and in Insights and always the sum of the lines under "How I got to this number". Money that came in once (a sale last month) no longer counts as if it would come again

**Budget from your income**
- Plan › Budgets › **Plan from your income**: your fixed income (Cryo suggests what it found, like your salary) and, if you want, your variable income (counted at its weakest month). The 50/30/20 split is a starting point you adjust; limits per category start from what you usually spend, shrink together when they do not fit, and never go below your recurring bills. Nothing changes until you tap "Use these limits"
- Where the saving part goes, by **type** only (never a product or bank): emergency fund (6 months of essentials, with how far you are), goals with a date, long term
- **Budgets and recurring bills**: when a category's bills do not fit its budget, Cryo suggests adjusting it (on saving a bill and at the top of Budgets). Bills that are not monthly enter only in their month, as a one-month adjustment. "Not now" hides it until those bills change, and you can move a bill to another category or a new one

**The year ahead**
- **"How will I end the year?"**: your balance until 31 December (and, from October, next year too), with the 8-in-10 range — non-monthly bills, card bills, instalments, debts, planned budgets and your pace. On first view the chart zooms to red signals that pulse: the first day it may go negative, the tightest day and each big non-monthly bill. Then drag and pinch freely; "See the whole period" goes back. It replaces "Next months"
- **Goals forecast**, in Plan › Goals: at the current pace, do your goals fit? The expected leftover goes first to the goals with the nearest deadline: "on time", "gets there in March, 2 months late" or "nothing left for it", and how much a month would be missing

**Statements and bills** (requested by users)
- **Each entry shows its account**: a dot in the account's or card's colour and its name in bold, in one statement with all of them. **"All accounts"** filters the Statement by one account or card, and the top summary becomes that account's own
- **Account statement**: the account screen is now a statement by month, grouped by day, with the balance after each entry and at the end of the day, like your bank's — with filters and search
- **Scheduled entries look scheduled**: another background tone and a little clock
- **"Upcoming"** in the Statement lists the month's bills not yet paid, with their total and three actions: Paid, Adjust (another amount, account or day) and **Skip this month** (the gym that does not charge in the holidays). A skipped month leaves the list, alerts and forecasts; "Count it again" undoes it
- **Date "Last: …"**: the last day you used is one tap away, and entries started from an account screen start on it — handy to type in an old statement. A new purchase from the card screen goes to the statement you were looking at

**Languages**
- **Russian, Ukrainian, Arabic and Hebrew**, with the rouble, hryvnia, shekel, Saudi riyal, UAE dirham and Egyptian pound. Arabic and Hebrew run right to left, and Arabic uses the 0–9 digits of your bank and keyboard. Logging by phrase or voice and statement import work in all 14 languages

**Fixes**
- The language list (Settings › Language and currency) no longer trembles; every sheet in the app now goes through one component that cannot get stuck under the status bar
- Database version 6: skipped bill months. Existing data stays exactly as it was
- **From an independent code audit** (each fix has a test that fails on the old code):
  - One scheduled salary (or subscription) no longer removes that whole recurrence from the 12-month and year forecasts: it replaces only the occurrence it covers
  - A scheduled debt payment covers the instalment due nearest to it, and only inside the forecast period: a March payment no longer hides the December instalment, and nothing counts twice
  - Statement import: two purchases with the same amount on the same card statement are no longer taken for one (only an instalment matches across the statement), and each line is paired with the closest-date entry instead of the first one in the file
  - An unprotected backup with the word "cipher" in its data (an account named so) opens without asking for a password
  - Voice: closing the model always waits for the work in progress, so no call ever reaches a released model; the downloaded model is checked again by its SHA-256 the first time it is used after the app opens, an interrupted copy leaves no file behind, and a good model that fails to open (low memory) is no longer deleted

## 1.5 — voice on your phone, a financial engine, smart alerts and bills that match your statement

Everything built since 1.4, in one release. All of it still runs on your phone, with no internet.

**New look**
- **New icon**: the square C, now golden, with thickness and a thread of light
- **Depth across the app**: soft cards on a grouped background, grouped lists, a main button with volume and a light vibration on touch
- Cryo's own illustrations instead of keyboard emoji; large text (200%) checked on the main screens

**Log faster**
- **Voice understood on your phone** (Whisper, running locally; the audio never becomes a file): a live "echo" screen shows the words as you speak. It understands spoken numbers, corrections ("32, no, 35"), your own nicknames and several entries in one sentence. Phones that cannot run it use the phone's own offline recogniser
- **The voice button sits in the middle of the bottom bar**, on every tab: tap to speak, **hold to type**

**Understand your money**
- **Financial engine**: finds what repeats by itself (salary, rent, subscriptions, a new price, a late payment), shows the next 3, 6 and 12 months, flags out-of-pattern and repeated charges, gives a financial health score (0–100, in six parts), the interest hidden in your debts with a plan to pay them off, the real return of your investments and when each goal gets there
- **A month forecast whose range keeps its promise**: several simple methods, weighed by how well each one would have predicted your own past months. "Between X and Y, in 8 of 10 scenarios" is checked against your past before it is shown, and the forecast says what weighed most
- **Budgets**: how each category should close the month and the chance of going over its limit, a monthly overview, and **moving budget between categories for this month only**
- **Investments, "if it keeps going like before"**: where they could be in 1, 3 and 5 years with your usual contributions

**Alerts that help and never nag**
- **Smart alerts, one at a time**: a bill due tomorrow (with **Paid** and **Remind me tomorrow** right in the notification), a budget close to its limit, a card statement closing, payday, weekly and monthly summaries. At most one regular alert a day, at two times only
- **Daily reminder** at the time you choose, only if you logged nothing that day
- **Animated notifications** with a sticker drawn for each situation, and **shopping mode, live** (Android 16 Live Updates and the Now Bar on One UI 8)
- **Celebration moments**: goal reached, budget at 80% or over (with a tip on where to cover it from), logging streaks, how last month closed
- **Cryo's own sounds**, soft and muffled with a thread of ice crystal on top. They follow your phone's silent mode and can be turned off

**Bills, cards and your bank statement**
- **Bills match your bank statement**: when you import a statement, Cryo recognises the line that pays a bill ("NETFLIX.COM 59.99" is your Netflix bill), links it instead of creating a second entry, and the bill shows as paid. The forecast no longer counts that bill twice
- **Tidy up what was already imported**: Plan › Bills shows "payments found" and "paid twice" suggestions, one tap each, always with undo. "Paid" looks for the payment in your statement before creating a new one, and undoing never deletes an imported entry
- **Create the bill later**: add a bill and Cryo asks whether entries you already have are that bill. It also learns your bank's nickname for it ("DEB AUT CIA ENERG" = Electricity), keeping only a hash
- **Credit card refunds, by hand** (requested by a user): a **Refund** button on the card screen, or choose the card for an income entry. A refund lowers the statement, and editing one keeps it on the card
- **Card statement totals that match your bank** (requested by a user): editing a card purchase no longer moves it to another statement. You can **choose the statement** a purchase, refund or payment belongs to, and **Adjust total** records the difference to what your bank shows as a visible, deletable adjustment

**Yours**
- **Your profile**: the circle on Home is a button that opens a profile panel (it replaces the gear). Use your initial, a Cryo drawing, an emoji or **your own photo** (picked with Android's photo picker, no new permission; it stays on this phone only)
- **"Learn Cryo"**: a local guide that notices what you have not used yet and shows one tip at a time, at most one a day and three a week, with **Show me** (it opens the right screen and highlights the spot) and **Not now**. A list with all 18 lessons shows what you already use. Plain rules running on your phone, no AI; the guide only stores counts and dates

**Protected**
- **Password-protected backups** (optional, AES-256): the password is asked for when restoring and is never stored. Reminders show no name or amount on the lock screen
- **A firmer lock**: every fresh start asks to unlock, and turning the lock on confirms it once. On Android 8 to 12, the app is hidden from screenshots and recent apps while the lock is on
- **Fixes from a full code review**: a protected backup is never saved without protection, damaged or oversized backup files are refused with a clear message, and the spreadsheet export no longer runs formulas typed into descriptions
- Every bug fixed so far now has a test that fails if it comes back (about 940 automated tests)

- **Bills are not all monthly** (requested by a user): choose the rhythm — every month, every 2, 3 or 6 months, or once a year (vehicle tax, insurance, yearly subscriptions) — set the first due date, split each cycle into instalments, type the one-off price to see how much the instalments add in interest, and give the bill an end date. Templates in your language fill in the name, rhythm and day
- **Pick any card statement**: the chips show the nearby ones and "Other…" opens the whole list of the card's statements, with each total, so old purchases land where your bank put them
- **The forecast answers in one line** whether your balance goes below zero, from when, and what the lowest expected balance is
- **Support**: Settings › About links to Buy Me a Coffee. The app still has no internet permission — your browser opens the page
- The undo bar no longer covers the "+" button, and floating buttons now have a name for screen readers
- Database version 5: bills gained rhythm, instalments, one-off price and end date. Existing bills stay monthly, exactly as they were

- **Balance that matches the bank, by itself**: a statement only lists what moved in the period; what was already in the account is its opening balance. The PDF reader now reads the opening and closing balances, the import sets the account's opening balance on its own (no entry is created) and the final screen shows the steps the way the bank does — balance before, money in, money out, balance at the end — next to Cryo's balance on the same day, with undo. It works with OFX too (the opening balance is worked out from the file's own balance), and reopening a statement that is already in Cryo fixes the balance without importing anything again. When some difference is left, one tap on "Match the bank balance" settles it.
- **Search with a period and by amount**: the Statement search now lets you pick where to look — everything, one month or one year — and understands amounts ("32" finds 32.00 and 32.50), besides name, note and category. It shows how many entries were found and how much came in and went out.
- **Bills paid outside**: when marking a bill as paid you can choose "Do not change any account balance", for what you paid in cash that Cryo does not track. The bill is settled and the month still counts it, but no balance moves.
- **Delete a whole import**: "Imports you made" lists each import with what it brought, and removes it in one go, with undo. Deleting removes only what came from that file
- **Refund a transaction**: one tap creates the opposite entry, with the original kept in your history
- **Statement reading fixed in three places** (found with a real bank statement): a company tax number next to the amount no longer becomes part of it, the page header no longer moves every later entry to the first day of the period, and a dash inside a description no longer flips an expense into income. With these, a real statement now matches the bank to the cent
- Settings › Alerts now updates as soon as you change something, instead of after leaving the screen

**Good to know**
- New permissions: **microphone** (asked only on your first tap on the voice button) and **promoted notifications** (Android 16 live updates; it asks you nothing). Still no internet permission
- The app grows from about 6 MB to about 65 MB, because the speech model ships inside it
- Database version 4 (monthly budget moves, no-spend days, goal illustrations); old backups still open

## 1.4 — 10 languages, currencies and a new look

- **10 languages**: Brazilian Portuguese, English, Spanish, French, German, Italian, Japanese, Korean, Chinese (simplified) and Hindi. Cryo follows your phone's language (English if it is not one of the 10), and you can switch right away in Settings › Language and currency
- **App currency**: real, dollar, euro, pound, yen, won, yuan, rupee and more (20 in total), written the way each country writes money. The default comes from your phone's country. Switching the currency does not convert amounts: it only changes the symbol (Cryo has no internet and no exchange rates)
- **Phrase and voice entry in every language**: "lunch 25 on debit", "almuerzo 12,50 con tarjeta de débito", "コーヒー500円", "점심 12000원 카드로", "午饭50元", "चाय 20 रुपये नकद". It understands amounts like 1,234.56, 1万5千円 and 3만원, dates in each country's format and installments ("10 installments", "12回払い", "分12期")
- **Import statements from other countries**: column names in the 10 languages, month-before-day dates (US) detected from the file itself, amounts in each country's format, files in Shift_JIS, EUC-KR/CP949 and GB18030, PDFs in other layouts and card bill payments recognized in other languages too
- **New, tidier look** with Cryo's colors: a colored header on Home, clean sections and shortcuts. There are now 4 tabs: Home, Activity, Plan and Insights; the Wallet (accounts, cards, investments and debts) opens from Home
- **Restore a backup on first launch**: people switching phones start with their data right away
- **How to use Cryo**: a 5-page animated tour shows, on first launch, how to log by phrase, the monthly forecast, cards and installments, planning and privacy, in your language and currency. You can see it again in Settings › About
- **Smooth animations**: screens slide when opening and going back, tabs switch with a fade, the balance counts up to the new value, bars and charts grow as they appear and Activity animates what comes in and goes out. With Android's "Remove animations" on, everything shows up immediately
- Default categories are created in the app's language, with each country's keywords; existing users' categories do not change
- The store page (F-Droid) is also in the 10 languages, with screenshots in each of them
- **GitHub page in the 10 languages**, with English as the main one
- Sample data in test mode is scaled to each currency (a salary in yen or won looks real)
- **License**: starting with this version, Cryo is distributed under the GNU AGPL v3 or later (up to 1.3, GNU GPL v3 or later). Still free software, no ads and no internet

## 1.3 — statement import and developer mode

- **Import bank statements** (Settings › Your data, or the ↥ button on an account or card screen): OFX, CSV, XLSX spreadsheets (and the ".xls" many banks export) and PDF, read on the phone itself
- Before importing, you review the list: a suggested category on each line (from keywords and from what you have logged before), and you can change the description or the category, or leave a line out
- What is already in Cryo stays unchecked: transactions imported before and those that look like something already there (same amount, up to 3 days apart), including the card bill payment that already came in through the card statement
- Card bills: choose which bill the purchases go into (or go by each purchase's date); if the bank exports purchases as positive amounts, Cryo flips the signs itself and tells you
- A card bill payment in the account statement becomes a card payment (the spending is not counted twice); refunds become a credit on the bill
- CSV and spreadsheets: Cryo finds the columns by itself, even with the bank's name above the table; when it is not sure, it asks. Bills with the installment in its own column or with purchases in dollars (like C6's) work too. Password-protected PDFs also work (the password is not stored)
- After importing: comparison with the balance reported by the bank and a button to undo everything
- **Developer mode** (tap the version 7 times in Settings › About): a test mode with a separate database and sample data, sample statements in every format, a test JSON and a reading report with an anonymous version to ask for help without showing your data. Nothing from test mode reaches your real data
- Reminders and automatic backup keep taking care of the real data even in test mode
- Fix: the fingerprint or password lock now also appears when Android closes the app in the background and the screen comes back by itself
- After unlocking, the app goes back to exactly the screen you were on (it used to go back to Home)
- With the lock on, nothing of the app shows behind the lock screen (not even a window that was open), and Cryo's thumbnail in Recents does not show your data (Android 13 or newer)

## 1.2 — automatic backup

- **Automatic backup** (Settings › Automatic backup): Cryo saves your data by itself, every day, week or month
- To a folder on the phone: always replace the same file or keep several copies (5, 10, 30 or all); only the oldest automatic copies are deleted, other files in the folder are never touched
- To the cloud: a file on Google Drive, OneDrive, Nextcloud or another cloud installed on the phone, updated with each backup. The cloud app is the one that uploads the file: Cryo still has no internet permission
- Folder and cloud can be used together, and the "Back up now" button saves right away
- If nothing changed since the last backup, no identical copy is written
- Safeguards: automatic backup only replaces or deletes files this phone wrote; when you pick a place that already has another backup, Cryo shows both and asks (and you can restore from there, handy when switching phones); if another phone changes the file, or if many transactions suddenly disappear, the backup pauses and warns you
- Notification when a backup cannot be saved
- In Settings, "Make a backup" is now called "Save a copy now"

## 1.1 — debts and archive

- New **Debts** area: loans, financing, agreements, credit card/overdraft and money owed to people
- Shows how much is left, paid and late installments, how much of your income goes to installments and when you will be debt-free
- Paying an installment with interest or a fee, paying ahead, settling with a discount and correcting the balance
- "I borrowed" goes into the account without counting as income
- Installments show up in Plan › Bills, in the monthly forecast, in Home alerts and in reminders
- Phrase entry understands "paid the motorcycle installment" and "borrowed 300 from John"
- Net worth now subtracts debts
- New archive for goals (Plan › Goals › Archived goals) and for accounts, cards and investments (Wallet › Archived), with an option to restore
- Backups from version 1.0 keep working
- Reproducible build: the APK on GitHub and the one on F-Droid are identical and signed with the same key

## 1.0 — first public version

- Phrase and voice entry ("lunch 12.50 on debit", "tv 1200 in 10 installments on credit card")
- Overview with balance, net worth and the month's summary
- End-of-month forecast and a daily spending limit
- Spending heatmap and money flow
- Credit cards with bills, limit and installment purchases
- Recurring bills with due-date reminders
- Budget per category with warnings at 80% and 100%
- Goals and savings pots, investments and transfers between accounts
- Lock with fingerprint, face or password; mode to hide amounts
- Backup to a file and export to a spreadsheet (CSV)
- Material You, light and dark themes
